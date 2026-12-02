package com.chuniex.anb.issue6.versioncheck;

/** Compares the four public build fields reported in issue 6, entirely on device. */
final class VersionReport {
    enum Field {
        MODEL("型号", "ANB-AN00"),
        SDK("Android SDK", "35"),
        FIRMWARE("完整固件", "ANB-AN00 9.0.0.230(CHNC00E230R4P5FE55)"),
        KERNEL("内核版本", "5.10.236-android12-9-gd671cf8c2b02");

        final String label;
        final String expected;

        Field(String label, String expected) {
            this.label = label;
            this.expected = expected;
        }
    }

    enum Status {
        MATCH("匹配"), DIFFERENT("不同"), MISSING("未读到");

        final String label;
        Status(String label) {
            this.label = label;
        }
    }

    private final String[] actual;

    VersionReport(String model, int sdk, String firmware, String kernel) {
        actual = new String[] {model, sdk > 0 ? Integer.toString(sdk) : null, firmware, kernel};
    }

    String value(Field field) {
        return actual[field.ordinal()];
    }

    Status status(Field field) {
        String value = value(field);
        if (value == null || value.isEmpty() || "unknown".equals(value)) return Status.MISSING;
        return field.expected.equals(value) ? Status.MATCH : Status.DIFFERENT;
    }

    boolean matches() {
        for (Field field : Field.values()) {
            if (status(field) != Status.MATCH) return false;
        }
        return true;
    }

    // Unknown field values stay on the device. Only known constants and statuses are copied.
    String publicSummary() {
        StringBuilder report = new StringBuilder("ANB 只读版本核对 #6 v0.1\n");
        report.append(matches() ? "四项匹配" : "四项未全部匹配");
        for (Field field : Field.values()) {
            Status status = status(field);
            report.append('\n').append(field.label).append("　").append(status.label);
            if (status == Status.MATCH) report.append("　").append(field.expected);
        }
        return report.toString();
    }
}
