package com.chuniex.anb.issue6.versioncheck;

public final class VersionReportTest {
    private static final String MODEL = "ANB-AN00";
    private static final String FIRMWARE = "ANB-AN00 9.0.0.230(CHNC00E230R4P5FE55)";
    private static final String KERNEL = "5.10.236-android12-9-gd671cf8c2b02";

    public static void main(String[] args) {
        VersionReport exact = new VersionReport(MODEL, 35, FIRMWARE, KERNEL);
        check(exact.matches() && exact.publicSummary().contains(FIRMWARE));
        for (String other : new String[] {
                FIRMWARE.replace("R4", "R2"), FIRMWARE.replace("FE55", ""),
                FIRMWARE.replace("FE55", "FE56"), FIRMWARE.replace("R4P5FE55", "R2P5"),
                FIRMWARE + " ", FIRMWARE.replace("CHN", "chn"), null, "", "unknown"}) {
            check(!new VersionReport(MODEL, 35, other, KERNEL).matches());
        }
        check(!new VersionReport("ANP-AN00", 35, FIRMWARE, KERNEL).matches());
        check(!new VersionReport(MODEL, 34, FIRMWARE, KERNEL).matches());
        check(!new VersionReport(MODEL, 35, FIRMWARE, KERNEL + "-other").matches());
        VersionReport hidden = new VersionReport(null, 0, "private value", "");
        check(hidden.status(VersionReport.Field.MODEL) == VersionReport.Status.MISSING);
        check(hidden.status(VersionReport.Field.SDK) == VersionReport.Status.MISSING);
        check(hidden.status(VersionReport.Field.KERNEL) == VersionReport.Status.MISSING);
        check(hidden.status(VersionReport.Field.FIRMWARE) == VersionReport.Status.DIFFERENT);
        check(!hidden.matches() && !hidden.publicSummary().contains("private value"));
        System.out.println("Version match, near misses, missing fields and public summary passed");
    }

    private static void check(boolean condition) {
        if (!condition) throw new AssertionError();
    }
}
