import static org.junit.Assert.*;

import java.time.LocalDate;
import java.util.List;
import org.junit.Test;

public class ReportExporterTest {

    @Test
    public void writesTheBillAndEveryAppliance() throws Exception {
        StringBuilder out = new StringBuilder();
        ReportExporter.write(out, "Riya", "riya@example.com", new BillDao.Reading(512, 3328),
                List.of(new ApplianceDao.Appliance("Air conditioner", 1500, 6),
                        new ApplianceDao.Appliance("Ceiling fan", 75, 12)),
                LocalDate.of(2026, 12, 14));
        String csv = out.toString();
        assertTrue(csv.startsWith("WattWise report,2026-12-14\n"));
        assertTrue(csv.contains("512.00,6.50,3328.00\n"));
        assertTrue(csv.contains("Air conditioner,1500.00,6.00,270.00,1755.00,90.91\n"));
        assertTrue(csv.contains("Ceiling fan,75.00,12.00,27.00,175.50,9.09\n"));
        assertTrue(csv.contains("Total,,,297.00,1930.50,100\n"));
    }

    @Test
    public void saysWhenThereIsNoReading() throws Exception {
        StringBuilder out = new StringBuilder();
        ReportExporter.write(out, "Riya", "riya@example.com", null, List.of(), LocalDate.of(2026, 12, 1));
        assertTrue(out.toString().contains("No reading saved,,\n"));
        assertTrue(out.toString().contains("Total,,,0.00,0.00,0\n"));
    }

    @Test
    public void quotesFieldsWithCommasAndQuotes() {
        assertEquals("\"Fan, bedroom\"", ReportExporter.field("Fan, bedroom"));
        assertEquals("\"The \"\"big\"\" TV\"", ReportExporter.field("The \"big\" TV"));
        assertEquals("Plain", ReportExporter.field("Plain"));
    }

    @Test
    public void suggestsAMonthlyFileName() {
        assertEquals("wattwise-report-2026-03.csv", ReportExporter.suggestedFileName(LocalDate.of(2026, 3, 9)));
    }
}
