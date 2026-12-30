package app.capgo.agerange;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.google.android.gms.tasks.OnCanceledListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.play.agesignals.AgeSignalsManager;
import com.google.android.play.agesignals.ApplicableAgeFeaturesRequest;
import com.google.android.play.agesignals.ApplicableAgeFeaturesResult;
import com.google.android.play.agesignals.model.ApplicableAgeFeature;
import java.util.Set;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

public class ApplicableAgeFeaturesTest {

    private final AgeSignalsManager manager = mock(AgeSignalsManager.class);
    private final Task<ApplicableAgeFeaturesResult> task = mock();
    private final Runnable mandatory = mock(Runnable.class);
    private final Runnable optional = mock(Runnable.class);
    private final Runnable unavailable = mock(Runnable.class);

    @Before
    public void startProbe() {
        when(manager.getApplicableAgeFeatures(any(ApplicableAgeFeaturesRequest.class))).thenReturn(task);
        MandatorySharingProbe.resolve(manager, mandatory, optional, unavailable);
    }

    private void completeWith(Set<Integer> features) {
        ArgumentCaptor<OnSuccessListener<ApplicableAgeFeaturesResult>> listener = ArgumentCaptor.captor();
        verify(task).addOnSuccessListener(listener.capture());
        listener.getValue().onSuccess(ApplicableAgeFeaturesResult.builder().setFeatures(features).build());
    }

    @Test
    public void mandatorySharingRequestsAccess() {
        completeWith(Set.of(ApplicableAgeFeature.MANDATORY_SHARING));
        verify(mandatory).run();
        verifyNoInteractions(optional, unavailable);
    }

    @Test
    public void emptyFeaturesSkipAccess() {
        completeWith(Set.of());
        verify(optional).run();
        verifyNoInteractions(mandatory, unavailable);
    }

    @Test
    public void unrelatedFeatureDoesNotTriggerAccess() {
        completeWith(Set.of(Integer.MAX_VALUE));
        verify(optional).run();
        verifyNoInteractions(mandatory, unavailable);
    }

    @Test
    public void canceledLookupFallsBackWithoutPrompting() {
        ArgumentCaptor<OnCanceledListener> listener = ArgumentCaptor.captor();
        verify(task).addOnCanceledListener(listener.capture());
        listener.getValue().onCanceled();
        verify(unavailable).run();
        verifyNoInteractions(mandatory, optional);
    }

    @Test
    public void failedLookupFallsBackWithoutPrompting() {
        ArgumentCaptor<OnFailureListener> listener = ArgumentCaptor.captor();
        verify(task).addOnFailureListener(listener.capture());
        listener.getValue().onFailure(new Exception("Play unavailable"));
        verify(unavailable).run();
        verifyNoInteractions(mandatory, optional);
    }
}
