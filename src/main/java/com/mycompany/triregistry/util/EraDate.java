package com.mycompany.triregistry.util;

import java.time.LocalDate;
import java.time.chrono.JapaneseDate;
import java.time.temporal.ChronoField;

/**
 * 画面項目一覧表「システム日付」の編集: 「元号コード 年.月.日」(例: 令和8年12月10日 → "5 8.12.10")。
 * 元号コード: 1=明治, 2=大正, 3=昭和, 4=平成, 5=令和
 */
public final class EraDate {

    private EraDate() {
    }

    public static String format(LocalDate date) {
        JapaneseDate jd = JapaneseDate.from(date);
        // java.time の JapaneseEra#getValue は 明治=-1, 大正=0, 昭和=1, 平成=2, 令和=3
        int eraCode = jd.getEra().getValue() + 2;
        int year = jd.get(ChronoField.YEAR_OF_ERA);
        return eraCode + " " + year + "." + date.getMonthValue() + "." + date.getDayOfMonth();
    }

    public static String today() {
        return format(LocalDate.now());
    }
}
