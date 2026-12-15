package mission.steps;

import io.cucumber.datatable.DataTable;
import org.testng.Assert;

import java.util.List;
import java.util.Map;

final class Tables {

    private Tables() {
    }

    static Map<String, String> singleRow(DataTable table, String what) {
        List<Map<String, String>> rows = table.asMaps();
        Assert.assertEquals(rows.size(), 1,
                "The " + what + " table should have exactly one data row under the header, but had " + rows.size());
        return rows.get(0);
    }
}
