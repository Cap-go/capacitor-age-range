package app.capgo.agerange;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import app.capgo.agerange.classes.CustomExceptions;
import org.junit.Test;

public class AgeRangeTest {

    @Test
    public void normalizeAccessMode_preservesKnownModes() {
        assertEquals(AgeRange.ACCESS_NEVER, AgeRange.normalizeAccessMode("never"));
        assertEquals(AgeRange.ACCESS_ALWAYS, AgeRange.normalizeAccessMode("always"));
        assertEquals(AgeRange.ACCESS_WHEN_MANDATORY, AgeRange.normalizeAccessMode("whenMandatory"));
    }

    @Test
    public void normalizeAccessMode_unknownFallsBackToNever() {
        assertEquals(AgeRange.ACCESS_NEVER, AgeRange.normalizeAccessMode(""));
        assertEquals(AgeRange.ACCESS_NEVER, AgeRange.normalizeAccessMode("whenever"));
        assertEquals(AgeRange.ACCESS_NEVER, AgeRange.normalizeAccessMode("ALWAYS"));
    }

    @Test
    public void mapStatusCode_mapsAgeSignalsErrorCodes() {
        assertSame(CustomExceptions.API_NOT_AVAILABLE, AgeRange.mapStatusCode(-1));
        assertSame(CustomExceptions.PLAY_STORE_NOT_FOUND, AgeRange.mapStatusCode(-2));
        assertSame(CustomExceptions.PLAY_SERVICES_NOT_FOUND, AgeRange.mapStatusCode(-4));
        assertSame(CustomExceptions.APP_NOT_OWNED, AgeRange.mapStatusCode(-9));
        assertSame(CustomExceptions.INTERNAL_ERROR, AgeRange.mapStatusCode(-100));
    }

    @Test
    public void mapStatusCode_keepsLegacyCodesAndUnknown() {
        assertSame(CustomExceptions.API_NOT_AVAILABLE, AgeRange.mapStatusCode(25000));
        assertSame(CustomExceptions.INTERNAL_ERROR, AgeRange.mapStatusCode(25009));
        assertNull(AgeRange.mapStatusCode(-11));
        assertNull(AgeRange.mapStatusCode(0));
    }
}
