package com.kiri.domain.mission.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// 상세 화면 지도는 GeoLocation 이 있을 때만 그린다. 찍을 수 없는 좌표는 만들지 않는다
class GeoLocationTest {
    @Test fun validCoordinatesAreKept() {
        assertEquals(GeoLocation(37.5665, 126.978), GeoLocation.of(37.5665, 126.978))
        // 경계값은 유효한 좌표다
        assertEquals(GeoLocation(-90.0, 180.0), GeoLocation.of(-90.0, 180.0))
    }

    @Test fun missingCoordinateHidesMap() {
        assertNull(GeoLocation.of(null, 126.978))
        assertNull(GeoLocation.of(37.5665, null))
        assertNull(GeoLocation.of(null, null))
    }

    @Test fun outOfRangeOrNonFiniteCoordinateHidesMap() {
        assertNull(GeoLocation.of(90.0001, 126.978))
        assertNull(GeoLocation.of(37.5665, -180.0001))
        assertNull(GeoLocation.of(Double.NaN, 126.978))
        assertNull(GeoLocation.of(37.5665, Double.POSITIVE_INFINITY))
    }

    @Test fun zeroZeroIsTreatedAsMissing() {
        assertNull(GeoLocation.of(0.0, 0.0))
        // 한쪽만 0 이면 실제 좌표일 수 있어 남긴다
        assertEquals(GeoLocation(0.0, 126.978), GeoLocation.of(0.0, 126.978))
    }
}
