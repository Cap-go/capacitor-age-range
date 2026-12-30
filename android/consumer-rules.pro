# MandatorySharingProbe reflects on the public Play Age Signals 0.0.6+ API.
-keep class com.google.android.play.agesignals.ApplicableAgeFeaturesRequest { *; }
-keep class com.google.android.play.agesignals.ApplicableAgeFeaturesRequest$Builder { *; }
-keep class com.google.android.play.agesignals.ApplicableAgeFeaturesResult {
    public java.util.Set features();
}
-keep interface com.google.android.play.agesignals.model.ApplicableAgeFeature {
    public static final int MANDATORY_SHARING;
}
-keep interface com.google.android.play.agesignals.AgeSignalsManager {
    public *** getApplicableAgeFeatures(...);
}
