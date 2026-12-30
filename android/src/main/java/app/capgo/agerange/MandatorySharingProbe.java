package app.capgo.agerange;

import androidx.annotation.NonNull;
import com.getcapacitor.Logger;
import com.google.android.gms.tasks.Task;
import com.google.android.play.agesignals.AgeSignalsManager;
import java.lang.reflect.Method;
import java.util.Set;

/**
 * Calls {@code getApplicableAgeFeatures()} via reflection so the plugin compiles against Play Age Signals 0.0.4+.
 * The method exists only from 0.0.6 onward.
 */
final class MandatorySharingProbe {

    private static final String MANDATORY_SHARING = "MANDATORY_SHARING";

    private MandatorySharingProbe() {}

    static void resolve(
        @NonNull AgeSignalsManager manager,
        @NonNull Runnable onMandatory,
        @NonNull Runnable onNotMandatory,
        @NonNull Runnable onUnavailable
    ) {
        try {
            Class<?> requestClass = Class.forName("com.google.android.play.agesignals.ApplicableAgeFeaturesRequest");
            Object request = buildFeaturesRequest(requestClass);
            Method getFeatures = AgeSignalsManager.class.getMethod("getApplicableAgeFeatures", requestClass);
            if (!(getFeatures.invoke(manager, request) instanceof Task<?> featuresTask)) {
                onUnavailable.run();
                return;
            }
            featuresTask.addOnSuccessListener((featuresResult) -> {
                if (featuresResult == null) {
                    onNotMandatory.run();
                    return;
                }
                boolean mandatory;
                try {
                    mandatory = featuresContainMandatorySharing(featuresResult);
                } catch (ReflectiveOperationException | RuntimeException exception) {
                    Logger.warn(
                        AgeRangePlugin.TAG,
                        "Could not read applicable age features, using checkAgeSignals only: " + exception.getMessage()
                    );
                    onUnavailable.run();
                    return;
                }
                if (mandatory) {
                    onMandatory.run();
                } else {
                    onNotMandatory.run();
                }
            });
            featuresTask.addOnCanceledListener(onUnavailable::run);
            featuresTask.addOnFailureListener((exception) -> {
                Logger.warn(AgeRangePlugin.TAG, "getApplicableAgeFeatures failed, using checkAgeSignals only: " + exception.getMessage());
                onUnavailable.run();
            });
        } catch (ReflectiveOperationException reflectiveOperationException) {
            onUnavailable.run();
        }
    }

    @NonNull
    private static Object buildFeaturesRequest(@NonNull Class<?> requestClass) throws ReflectiveOperationException {
        // Play returns package-private implementations. Invoke methods on their public API types.
        Method builderFactory = requestClass.getMethod("builder");
        Object builder = builderFactory.invoke(null);
        return builderFactory.getReturnType().getMethod("build").invoke(builder);
    }

    private static boolean featuresContainMandatorySharing(@NonNull Object featuresResult) throws ReflectiveOperationException {
        Class<?> resultClass = Class.forName("com.google.android.play.agesignals.ApplicableAgeFeaturesResult");
        Object features = resultClass.getMethod("features").invoke(featuresResult);
        Class<?> featureClass = Class.forName("com.google.android.play.agesignals.model.ApplicableAgeFeature");
        int mandatorySharing = featureClass.getField(MANDATORY_SHARING).getInt(null);
        return features instanceof Set<?> values && values.contains(mandatorySharing);
    }
}
