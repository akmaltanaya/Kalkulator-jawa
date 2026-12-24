package com.kalkulatorjawa.app;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputFilter;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.app.Activity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {

    /* ====== Rumus inti (sama persis dengan situs referensi) ====== */

    private static final String[] HARI = {"Sabtu", "Ahad", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu"};
    private static final String[] PASARAN = {"Kliwon", "Legi", "Pahing", "Pon", "Wage", "Kliwon"};
    private static final String[] BULAN = {"", "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"};

    private static final int[] PASARAN_COLOR = {
            0xFF7E22CE, // 0 (tidak dipakai)
            0xFFB45309, // 1 Legi
            0xFFBE185D, // 2 Pahing
            0xFF15803D, // 3 Pon
            0xFF1D4ED8, // 4 Wage
            0xFF7E22CE  // 5 Kliwon
    };

    static final class Hasil {
        int tg, bl, blRaw, th, thRaw;
        int A, AK, B, Ac, Bc;
        double JD;
        long JDI;
        double MH, MP;
        int HR, PS;
        String namaHari, namaPasaran;
    }

    static double frac(double x) {
        return x - Math.floor(x);
    }

    static Hasil hitungHP(int tg, int blRaw, int thRaw) {
        int bl = blRaw, th = thRaw;
        if (blRaw == 1 || blRaw == 2) {
            bl = blRaw + 12;
            th = thRaw - 1;
        }
        Hasil r = new Hasil();
        r.tg = tg;
        r.blRaw = blRaw;
        r.thRaw = thRaw;
        r.bl = bl;
        r.th = th;
        r.A = th / 100;                 // int(TH / 100), th selalu positif
        r.AK = r.A / 4;                 // int(A / 4)
        r.B = 2 + r.AK - r.A;           // 2 + AK - A
        r.Ac = (int) Math.floor(365.25 * th);
        r.Bc = (int) Math.floor(30.6001 * (bl + 1));
        r.JD = 1720994.5 + r.Ac + r.Bc + tg + r.B;
        r.JDI = (long) Math.floor(r.JD);
        r.MH = frac((r.JDI + 2) / 7.0);
        int hr = (int) Math.round(r.MH * 7 + 1);
        if (hr > 7) hr -= 7;
        if (hr == 0) hr = 7;
        r.HR = hr;
        r.MP = frac((r.JDI + 2) / 5.0);
        int ps = (int) Math.round(r.MP * 5);
        if (ps > 5) ps -= 5;
        if (ps < 0) ps = 0;
        r.PS = ps;
        r.namaHari = HARI[hr];
        r.namaPasaran = PASARAN[ps];
        return r;
    }

    /* ====== State ====== */

    private static final String STATE_DAY = "day";
    private static final String STATE_MONTH = "month";
    private static final String STATE_YEAR = "year";
    private static final String STATE_CAL_OPEN = "cal_open";
    private static final String STATE_HAS_RESULT = "has_result";
    private static final String STATE_DETAIL_OPEN = "detail_open";

    private EditText inDay, inMonth, inYear;
    private TextView errorMsg, btnToday, btnCalendar, btnHitung, btnDetail;
    private TextView calPrev, calNext, calLabel;
    private LinearLayout calendarWrap, calHead, calGrid;
    private LinearLayout resultCard, detailTable;
    private TextView resultDate, resultJdi, hariNum, hariName, pasaranNum, pasaranName, resultCombined;
    private ScrollView scroll;

    private Calendar today = Calendar.getInstance();
    private int calYear, calMonth;
    private boolean calOpen = false;
    private boolean detailOpen = false;
    private boolean hasResult = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inDay = findViewById(R.id.inDay);
        inMonth = findViewById(R.id.inMonth);
        inYear = findViewById(R.id.inYear);
        errorMsg = findViewById(R.id.errorMsg);
        btnToday = findViewById(R.id.btnToday);
        btnCalendar = findViewById(R.id.btnCalendar);
        btnHitung = findViewById(R.id.btnHitung);
        btnDetail = findViewById(R.id.btnDetail);
        calPrev = findViewById(R.id.calPrev);
        calNext = findViewById(R.id.calNext);
        calLabel = findViewById(R.id.calLabel);
        calendarWrap = findViewById(R.id.calendarWrap);
        calHead = findViewById(R.id.calHead);
        calGrid = findViewById(R.id.calGrid);
        resultCard = findViewById(R.id.resultCard);
        detailTable = findViewById(R.id.detailTable);
        resultDate = findViewById(R.id.resultDate);
        resultJdi = findViewById(R.id.resultJdi);
        hariNum = findViewById(R.id.hariNum);
        hariName = findViewById(R.id.hariName);
        pasaranNum = findViewById(R.id.pasaranNum);
        pasaranName = findViewById(R.id.pasaranName);
        resultCombined = findViewById(R.id.resultCombined);
        scroll = findViewById(R.id.scroll);

        buildCalendarHeader();

        boolean restored = savedInstanceState != null;
        if (restored) {
            inDay.setText(savedInstanceState.getString(STATE_DAY, ""));
            inMonth.setText(savedInstanceState.getString(STATE_MONTH, ""));
            inYear.setText(savedInstanceState.getString(STATE_YEAR, ""));
            calOpen = savedInstanceState.getBoolean(STATE_CAL_OPEN, false);
            detailOpen = savedInstanceState.getBoolean(STATE_DETAIL_OPEN, false);
            hasResult = savedInstanceState.getBoolean(STATE_HAS_RESULT, false);
        } else {
            inDay.setText(String.valueOf(today.get(Calendar.DAY_OF_MONTH)));
            inMonth.setText(String.valueOf(today.get(Calendar.MONTH) + 1));
            inYear.setText(String.valueOf(today.get(Calendar.YEAR)));
        }

        calYear = parseInt(inYear.getText().toString(), today.get(Calendar.YEAR));
        calMonth = parseInt(inMonth.getText().toString(), today.get(Calendar.MONTH) + 1);
        if (calMonth < 1 || calMonth > 12) calMonth = today.get(Calendar.MONTH) + 1;

        btnToday.setOnClickListener(v -> isiHariIni(true));
        btnCalendar.setOnClickListener(v -> toggleCalendar());
        btnHitung.setOnClickListener(v -> hitung(true));
        btnDetail.setOnClickListener(v -> toggleDetail());
        calPrev.setOnClickListener(v -> { calMonth--; if (calMonth < 1) { calMonth = 12; calYear--; } renderCal(); });
        calNext.setOnClickListener(v -> { calMonth++; if (calMonth > 12) { calMonth = 1; calYear++; } renderCal(); });
        calPrev.setOnLongClickListener(v -> { calYear--; renderCal(); return true; });
        calNext.setOnLongClickListener(v -> { calYear++; renderCal(); return true; });

        inYear.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                hitung(true);
                return true;
            }
            return false;
        });

        calendarWrap.setVisibility(calOpen ? View.VISIBLE : View.GONE);

        if (hasResult) {
            // renderResult sudah menerapkan status detailOpen
            hitung(false);
        } else {
            // Pre-fill tanggal hari ini (hasil muncul setelah user menekan tombol Hitung)
            isiHariIni(false);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_DAY, inDay.getText().toString());
        outState.putString(STATE_MONTH, inMonth.getText().toString());
        outState.putString(STATE_YEAR, inYear.getText().toString());
        outState.putBoolean(STATE_CAL_OPEN, calOpen);
        outState.putBoolean(STATE_HAS_RESULT, hasResult);
        outState.putBoolean(STATE_DETAIL_OPEN, detailOpen);
    }

    private static int parseInt(String s, int def) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return def;
        }
    }

    private void isiHariIni(boolean hitungLangsung) {
        today = Calendar.getInstance();
        int t = today.get(Calendar.DAY_OF_MONTH);
        int b = today.get(Calendar.MONTH) + 1;
        int y = today.get(Calendar.YEAR);
        inDay.setText(String.valueOf(t));
        inMonth.setText(String.valueOf(b));
        inYear.setText(String.valueOf(y));
        hitung(hitungLangsung);
    }

    private boolean validasi(int tg, int bl, int th) {
        if (tg < 1 || tg > 31 || bl < 1 || bl > 12 || th < 1 || th > 9999) {
            tampilError(getString(R.string.error_invalid));
            return false;
        }
        Calendar c = Calendar.getInstance();
        c.setLenient(false);
        c.set(Calendar.YEAR, th);
        c.set(Calendar.MONTH, bl - 1);
        c.set(Calendar.DAY_OF_MONTH, tg);
        try {
            c.getTime();
        } catch (Exception e) {
            tampilError(getString(R.string.error_not_exist));
            return false;
        }
        return true;
    }

    private void tampilError(String msg) {
        errorMsg.setText(msg);
        errorMsg.setVisibility(View.VISIBLE);
        resultCard.setVisibility(View.GONE);
        hasResult = false;
    }

    private void hitung(boolean scrollKeHasil) {
        int tg = parseInt(inDay.getText().toString(), -1);
        int bl = parseInt(inMonth.getText().toString(), -1);
        int th = parseInt(inYear.getText().toString(), -1);

        if (tg == -1 || bl == -1 || th == -1) {
            tampilError(getString(R.string.error_empty));
            return;
        }
        errorMsg.setVisibility(View.GONE);
        if (!validasi(tg, bl, th)) return;

        Hasil r = hitungHP(tg, bl, th);
        renderResult(r);
        hasResult = true;

        if (scrollKeHasil) {
            scroll.post(() -> scroll.smoothScrollTo(0, resultCard.getTop()));
        }
    }

    private static String ribuan(long n) {
        String s = String.valueOf(n);
        StringBuilder sb = new StringBuilder();
        int len = s.length();
        for (int i = 0; i < len; i++) {
            if (i > 0 && (len - i) % 3 == 0) sb.append('.');
            sb.append(s.charAt(i));
        }
        return sb.toString();
    }

    private void renderResult(Hasil r) {
        int psNum = r.PS == 0 ? 5 : r.PS;
        int accent = PASARAN_COLOR[psNum];

        resultDate.setText(r.tg + " " + BULAN[r.blRaw] + " " + r.thRaw);
        resultJdi.setText("JDI " + ribuan(r.JDI));
        hariNum.setText(String.valueOf(r.HR));
        hariName.setText(r.namaHari);
        pasaranNum.setText(String.valueOf(psNum));
        pasaranNum.setTextColor(accent);
        pasaranName.setText(r.namaPasaran);
        pasaranName.setTextColor(accent);
        resultCombined.setText(r.namaHari + " " + r.namaPasaran);

        detailTable.removeAllViews();
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"TG", "Tanggal Hisab", String.valueOf(r.tg)});
        rows.add(new String[]{"BL", r.blRaw <= 2 ? "Bulan Hisab (+12)" : "Bulan Hisab", String.valueOf(r.bl)});
        rows.add(new String[]{"TH", r.blRaw <= 2 ? "Tahun Hisab (−1)" : "Tahun Hisab", String.valueOf(r.th)});
        rows.add(new String[]{"A", "int(TH / 100)", String.valueOf(r.A)});
        rows.add(new String[]{"AK", "int(A / 4)", String.valueOf(r.AK)});
        rows.add(new String[]{"B", "2 + AK − A", String.valueOf(r.B)});
        rows.add(new String[]{"Ac", "int(365.25 × TH)", ribuan(r.Ac)});
        rows.add(new String[]{"Bc", "int(30.6001 × (BL+1))", String.valueOf(r.Bc)});
        rows.add(new String[]{"JD", "1720994.5+Ac+Bc+TG+B", ribuan((long) r.JD)});
        rows.add(new String[]{"JDI", "int(JD)", ribuan(r.JDI)});
        rows.add(new String[]{"MH", "frac((JDI+2) / 7)", String.format(Locale.US, "%.4f", r.MH)});
        rows.add(new String[]{"HR", "round(MH×7+1)", r.HR + " = " + r.namaHari});
        rows.add(new String[]{"MP", "frac((JDI+2) / 5)", String.format(Locale.US, "%.4f", r.MP)});
        rows.add(new String[]{"PS", "round(MP×5)", psNum + " = " + r.namaPasaran});

        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < rows.size(); i++) {
            String[] row = rows.get(i);
            View v = inflater.inflate(R.layout.item_detail_row, detailTable, false);
            TextView code = v.findViewById(R.id.dtCode);
            TextView label = v.findViewById(R.id.dtLabel);
            TextView val = v.findViewById(R.id.dtVal);
            code.setText(row[0]);
            code.setTextColor(accent);
            label.setText(row[1]);
            val.setText(row[2]);
            detailTable.addView(v);
            if (i < rows.size() - 1) {
                View div = new View(this);
                div.setLayoutParams(new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
                div.setBackgroundColor(0xFFF1EFEA);
                detailTable.addView(div);
            }
        }

        resultCard.setVisibility(View.VISIBLE);
        detailTable.setVisibility(detailOpen ? View.VISIBLE : View.GONE);
        btnDetail.setText(detailOpen ? "Sembunyikan detail" : "Lihat detail perhitungan");
    }

    private void toggleDetail() {
        detailOpen = !detailOpen;
        detailTable.setVisibility(detailOpen ? View.VISIBLE : View.GONE);
        btnDetail.setText(detailOpen ? "Sembunyikan detail" : "Lihat detail perhitungan");
    }

    /* ====== Kalender ====== */

    private int dp(int v) {
        return Math.round(getResources().getDisplayMetrics().density * v);
    }

    private void buildCalendarHeader() {
        calHead.removeAllViews();
        String[] hari = {getString(R.string.day_min), getString(R.string.day_sen), getString(R.string.day_sel),
                getString(R.string.day_rab), getString(R.string.day_kam), getString(R.string.day_jum),
                getString(R.string.day_sab)};
        for (int i = 0; i < 7; i++) {
            TextView tv = new TextView(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            tv.setLayoutParams(lp);
            tv.setText(hari[i]);
            tv.setTextSize(10);
            tv.setTextColor(0xFFA8A29E);
            tv.setGravity(android.view.Gravity.CENTER);
            tv.setPadding(0, dp(4), 0, dp(4));
            calHead.addView(tv);
        }
    }

    private void toggleCalendar() {
        calOpen = !calOpen;
        if (calOpen) {
            calYear = parseInt(inYear.getText().toString(), today.get(Calendar.YEAR));
            calMonth = parseInt(inMonth.getText().toString(), today.get(Calendar.MONTH) + 1);
            if (calMonth < 1 || calMonth > 12) {
                calMonth = today.get(Calendar.MONTH) + 1;
                calYear = today.get(Calendar.YEAR);
            }
            renderCal();
        }
        calendarWrap.setVisibility(calOpen ? View.VISIBLE : View.GONE);
    }

    private void renderCal() {
        calLabel.setText(BULAN[calMonth] + " " + calYear);

        int selTg = parseInt(inDay.getText().toString(), -1);
        int selBl = parseInt(inMonth.getText().toString(), -1);
        int selTh = parseInt(inYear.getText().toString(), -1);

        Calendar first = Calendar.getInstance();
        first.set(calYear, calMonth - 1, 1);
        int fd = first.get(Calendar.DAY_OF_WEEK); // 1 = Ahad ... 7 = Sabtu
        int offset = fd - 1;
        Calendar dimCal = Calendar.getInstance();
        dimCal.set(calYear, calMonth, 0);
        int dim = dimCal.get(Calendar.DAY_OF_MONTH);

        int todayD = today.get(Calendar.DAY_OF_MONTH);
        int todayM = today.get(Calendar.MONTH) + 1;
        int todayY = today.get(Calendar.YEAR);

        calGrid.removeAllViews();

        LinearLayout row = null;
        int col = 7;

        for (int d = 1; d <= dim; d++) {
            if (col == 7) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setLayoutParams(new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                calGrid.addView(row);
                col = 0;
                for (int i = 0; i < offset; i++) {
                    row.addView(buatSelKosong());
                    col++;
                }
            }
            boolean isToday = d == todayD && calMonth == todayM && calYear == todayY;
            boolean isSel = d == selTg && calMonth == selBl && calYear == selTh;
            row.addView(buatSelHari(d, isToday, isSel));
            col++;
        }
        if (row != null) {
            while (col < 7) {
                row.addView(buatSelKosong());
                col++;
            }
        }
    }

    private TextView buatSelKosong() {
        TextView tv = new TextView(this);
        tv.setLayoutParams(new LinearLayout.LayoutParams(0, dp(38), 1f));
        return tv;
    }

    private TextView buatSelHari(final int d, boolean isToday, boolean isSel) {
        TextView tv = new TextView(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(38), 1f);
        lp.setMargins(dp(2), dp(2), dp(2), dp(2));
        tv.setLayoutParams(lp);
        tv.setText(String.valueOf(d));
        tv.setGravity(android.view.Gravity.CENTER);
        tv.setTextSize(13);
        tv.setTypeface(Typeface.create("sans-serif", isSel || isToday ? Typeface.BOLD : Typeface.NORMAL));
        if (isSel) {
            tv.setBackgroundResource(R.drawable.bg_cal_selected);
            tv.setTextColor(Color.WHITE);
        } else if (isToday) {
            tv.setBackgroundResource(R.drawable.bg_cal_today);
            tv.setTextColor(0xFF1C1917);
        } else {
            tv.setTextColor(0xFF44403C);
        }
        tv.setClickable(true);
        tv.setOnClickListener(v -> pilihTanggal(d));
        return tv;
    }

    private void pilihTanggal(int d) {
        inDay.setText(String.valueOf(d));
        inMonth.setText(String.valueOf(calMonth));
        inYear.setText(String.valueOf(calYear));
        calOpen = false;
        calendarWrap.setVisibility(View.GONE);
        hitung(true);
    }
}
