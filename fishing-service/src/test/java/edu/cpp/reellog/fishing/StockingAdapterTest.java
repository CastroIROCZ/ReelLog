package edu.cpp.reellog.fishing;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

class StockingAdapterTest {
    private final Lake lake =
            new Lake(
                    "test",
                    "Test Lake",
                    "Orange",
                    33.9,
                    -117.8,
                    List.of("Test Lake"),
                    "",
                    "",
                    "",
                    "",
                    List.of());

    @Test
    void translatesAndMatchesCorrectCountyAndName() throws Exception {
        var json =
                new ObjectMapper()
                        .readTree(
                                """
   {"features":[{"attributes":{"WaterName":"Test Lake","Counties":"Orange","WeekOfPlantStart":"2026-12-14","FishType":"Trout","AnnouncePeriod":"future"}},{"attributes":{"WaterName":"Other Lake","Counties":"Orange","WeekOfPlantStart":"2026-12-14"}},{"attributes":{"WaterName":"Test Lake","Counties":"Other","WeekOfPlantStart":"2026-12-14"}}]}
   """);
        var records = new CdfwStockingAdapter().adapt(json, lake);
        assertEquals(1, records.size());
        assertEquals(LocalDate.of(2026, 12, 14), records.getFirst().week());
        assertEquals("CDFW scheduled", records.getFirst().status());
    }

    @Test
    void arcgisErrorNotTreatedAsEmptyData() throws Exception {
        var node = new ObjectMapper().readTree("{\"error\":{\"code\":400}}");
        assertThrows(
                IllegalStateException.class, () -> new CdfwStockingAdapter().adapt(node, lake));
    }

    @Test
    void countyFallbackSurvivesExternalFailure() {
        var adapter = mock(CdfwStockingAdapter.class);
        var countyLake =
                new Lake(
                        "test",
                        "Test Lake",
                        "Orange",
                        0,
                        0,
                        List.of(),
                        "",
                        "",
                        "",
                        "",
                        List.of(LocalDate.of(2026, 12, 14)));
        when(adapter.fetch(countyLake)).thenThrow(new IllegalStateException());
        var result = new LakeInformation(adapter).stocking(countyLake);
        assertEquals("CDFW unavailable", result.status());
        assertEquals(1, result.records().size());
        assertTrue(result.records().getFirst().status().contains("not confirmed"));
    }
}
