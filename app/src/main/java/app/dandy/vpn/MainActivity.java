package app.dandy.vpn;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MainActivity extends Activity {
    private static final String PREFS = "dandy_vpn";
    private static final String SERVERS = "servers";
    private LinearLayout serverList;
    private TextView emptyState;
    private ValueAnimator backgroundAnimator;
    private Spinner countrySpinner;
    private Spinner serverSpinner;
    private boolean updatingSelection;

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window window = getWindow();
        window.setStatusBarColor(Color.rgb(12, 3, 8));
        window.setNavigationBarColor(Color.rgb(12, 3, 8));
        window.getDecorView().setSystemUiVisibility(0);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(18), dp(20), dp(20));
        setContentView(root);

        GradientDrawable initial = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.rgb(10, 0, 0), Color.rgb(38, 0, 12), Color.rgb(13, 4, 10)});
        initial.setCornerRadius(dp(0));
        root.setBackground(initial);
        animateBackground(root);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content);

        TextView brand = text("DANDY VPN", 28, Color.WHITE, true);
        content.addView(brand);
        TextView subtitle = text("Your servers. Your connection.", 14, 0xFFBFAEB5, false);
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(-2, -2);
        subParams.topMargin = dp(4);
        content.addView(subtitle, subParams);

        TextView status = text("PRIVATE CONNECTION MANAGER", 11, 0xFFFF5475, true);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(-2, -2);
        statusParams.topMargin = dp(28);
        content.addView(status, statusParams);

        TextView heading = text("Choose a server", 22, Color.WHITE, true);
        LinearLayout.LayoutParams headingParams = new LinearLayout.LayoutParams(-2, -2);
        headingParams.topMargin = dp(8);
        content.addView(heading, headingParams);

        TextView hint = text("Import a configuration or add your own server.", 14, 0xFFD0C3C8, false);
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(-2, -2);
        hintParams.topMargin = dp(6);
        content.addView(hint, hintParams);

        TextView countryLabel = text("COUNTRY", 11, 0xFFE8B2C8, true);
        LinearLayout.LayoutParams countryLabelParams = new LinearLayout.LayoutParams(-2, -2);
        countryLabelParams.topMargin = dp(20);
        content.addView(countryLabel, countryLabelParams);
        countrySpinner = new Spinner(this);
        addSpinnerStyle(countrySpinner);
        content.addView(countrySpinner, new LinearLayout.LayoutParams(-1, dp(48)));

        TextView serverLabel = text("SERVER", 11, 0xFFE8B2C8, true);
        LinearLayout.LayoutParams serverLabelParams = new LinearLayout.LayoutParams(-2, -2);
        serverLabelParams.topMargin = dp(12);
        content.addView(serverLabel, serverLabelParams);
        serverSpinner = new Spinner(this);
        addSpinnerStyle(serverSpinner);
        content.addView(serverSpinner, new LinearLayout.LayoutParams(-1, dp(48)));

        Button connect = button("CONNECT");
        LinearLayout.LayoutParams connectParams = new LinearLayout.LayoutParams(-1, dp(54));
        connectParams.topMargin = dp(24);
        content.addView(connect, connectParams);
        connect.setOnClickListener(v -> {
            if (getSelectedServer() == null) {
                Toast.makeText(this, "Сначала добавьте и выберите сервер.", Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(this, "Сервер выбран. Реальное VPN-подключение появится после интеграции VPN engine.",
                    Toast.LENGTH_LONG).show();
        });

        TextView serversTitle = text("MY SERVERS", 12, 0xFFFF5475, true);
        LinearLayout.LayoutParams listTitleParams = new LinearLayout.LayoutParams(-2, -2);
        listTitleParams.topMargin = dp(30);
        content.addView(serversTitle, listTitleParams);

        serverList = new LinearLayout(this);
        serverList.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams listParams = new LinearLayout.LayoutParams(-1, -2);
        listParams.topMargin = dp(12);
        content.addView(serverList, listParams);

        emptyState = text("No servers added yet.", 14, 0xFFBFAEB5, false);
        serverList.addView(emptyState);

        Button add = button("+  ADD / IMPORT SERVER");
        LinearLayout.LayoutParams addParams = new LinearLayout.LayoutParams(-1, dp(52));
        addParams.topMargin = dp(18);
        content.addView(add, addParams);
        add.setOnClickListener(v -> showAddServerDialog());

        TextView footer = text("Dandy VPN  •  v0.1.0  •  Client preview", 11, 0xFF9E8992, false);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(-1, -2);
        footerParams.topMargin = dp(22);
        root.addView(footer, footerParams);

        setupSelection();
        refreshServers();
    }

    private void addSpinnerStyle(Spinner spinner) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF302833);
        bg.setCornerRadius(dp(13));
        spinner.setBackground(bg);
        spinner.setPadding(dp(12), 0, dp(12), 0);
    }

    private void setupSelection() {
        countrySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onNothingSelected(AdapterView<?> parent) { }
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (!updatingSelection) updateServerSpinner(null);
            }
        });
        serverSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onNothingSelected(AdapterView<?> parent) { }
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (!updatingSelection) {
                    String selected = getSelectedServer();
                    if (selected != null) getPreferences(MODE_PRIVATE).edit().putString("selected_server", selected).apply();
                }
            }
        });
    }

    private List<String> getSavedServers() {
        return new ArrayList<>(getPreferences(MODE_PRIVATE).getStringSet(SERVERS, Collections.emptySet()));
    }

    private void updateSelection(List<String> entries) {
        Set<String> countries = new java.util.TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (String entry : entries) {
            String[] p = entry.split("\\n", 3);
            if (p.length >= 3) countries.add(p[0]);
        }
        List<String> countryList = new ArrayList<>(countries);
        if (countryList.isEmpty()) countryList.add("No countries yet");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, countryList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        String preferred = getPreferences(MODE_PRIVATE).getString("selected_server", "");
        String preferredCountry = null;
        for (String entry : entries) if (entry.equals(preferred)) {
            String[] p = entry.split("\\n", 3);
            if (p.length > 0) preferredCountry = p[0];
        }
        updatingSelection = true;
        countrySpinner.setAdapter(adapter);
        if (preferredCountry != null && countryList.contains(preferredCountry))
            countrySpinner.setSelection(countryList.indexOf(preferredCountry));
        updatingSelection = false;
        updateServerSpinner(preferred);
    }

    private void updateServerSpinner(String preferred) {
        String country = countrySpinner.getSelectedItem() == null ? "" : countrySpinner.getSelectedItem().toString();
        List<String> names = new ArrayList<>();
        String preferredName = null;
        for (String entry : getSavedServers()) {
            String[] p = entry.split("\\n", 3);
            if (p.length >= 3 && p[0].equals(country)) {
                names.add(p[1]);
                if (entry.equals(preferred)) preferredName = p[1];
            }
        }
        if (names.isEmpty()) names.add("No servers in this country");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, names);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        updatingSelection = true;
        serverSpinner.setAdapter(adapter);
        if (preferredName != null && names.contains(preferredName)) serverSpinner.setSelection(names.indexOf(preferredName));
        updatingSelection = false;
    }

    private String getSelectedServer() {
        if (countrySpinner == null || serverSpinner == null || countrySpinner.getSelectedItem() == null || serverSpinner.getSelectedItem() == null) return null;
        String country = countrySpinner.getSelectedItem().toString();
        String name = serverSpinner.getSelectedItem().toString();
        for (String entry : getSavedServers()) {
            String[] p = entry.split("\\n", 3);
            if (p.length >= 3 && p[0].equals(country) && p[1].equals(name)) return entry;
        }
        return null;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(null, android.graphics.Typeface.BOLD);
        return view;
    }

    private Button button(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(Color.WHITE);
        button.setTextSize(14);
        button.setAllCaps(false);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFFE60035);
        bg.setCornerRadius(dp(16));
        button.setBackground(bg);
        return button;
    }

    private void animateBackground(View view) {
        backgroundAnimator = ValueAnimator.ofFloat(0f, 1f);
        backgroundAnimator.setDuration(6500);
        backgroundAnimator.setRepeatCount(ValueAnimator.INFINITE);
        backgroundAnimator.setRepeatMode(ValueAnimator.REVERSE);
        backgroundAnimator.addUpdateListener(anim -> {
            float t = (float) anim.getAnimatedValue();
            int middle = (Integer) new ArgbEvaluator().evaluate(t,
                    0xFF21000A, 0xFF420014);
            GradientDrawable bg = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    new int[]{0xFF080005, middle, 0xFF160008});
            view.setBackground(bg);
        });
        backgroundAnimator.start();
    }

    private void showAddServerDialog() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(8), dp(20), 0);

        EditText country = field("Country / region (e.g. Germany)");
        EditText name = field("Server name");
        EditText config = field("Paste config URI (VLESS, VMess, Trojan, SS, etc.)");
        config.setMinLines(3);
        config.setGravity(Gravity.TOP | Gravity.START);
        form.addView(country);
        form.addView(name);
        form.addView(config);

        new AlertDialog.Builder(this)
                .setTitle("Add your server")
                .setView(form)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {
                    String c = country.getText().toString().trim();
                    String n = name.getText().toString().trim();
                    String uri = config.getText().toString().trim();
                    if (c.isEmpty() || n.isEmpty() || uri.isEmpty()) {
                        Toast.makeText(this, "Заполните все поля.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (!uri.contains("://")) {
                        Toast.makeText(this, "Укажите корректный URI сервера.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String scheme = uri.substring(0, uri.indexOf(':')).toLowerCase(java.util.Locale.ROOT);
                    if (!java.util.Arrays.asList("vless", "vmess", "trojan", "ss", "shadowsocks", "hysteria2", "hy2", "tuic", "socks", "socks5", "wireguard", "wg").contains(scheme)) {
                        Toast.makeText(this, "Неподдерживаемый протокол: " + scheme, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Set<String> saved = new HashSet<>(getPreferences(MODE_PRIVATE)
                            .getStringSet(SERVERS, Collections.emptySet()));
                    saved.add(c + "\n" + n + "\n" + uri);
                    getPreferences(MODE_PRIVATE).edit().putStringSet(SERVERS, saved).apply();
                    refreshServers();
                })
                .show();
    }

    private EditText field(String hint) {
        EditText edit = new EditText(this);
        edit.setHint(hint);
        edit.setTextSize(14);
        edit.setSingleLine(false);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(6);
        edit.setLayoutParams(params);
        return edit;
    }

    private void refreshServers() {
        if (serverList == null) return;
        serverList.removeAllViews();
        List<String> entries = getSavedServers();
        Collections.sort(entries);
        if (countrySpinner != null && serverSpinner != null) updateSelection(entries);
        if (entries.isEmpty()) {
            serverList.addView(emptyState);
            return;
        }
        for (String entry : entries) {
            String[] parts = entry.split("\\n", 3);
            String country = parts.length > 0 ? parts[0] : "Unknown";
            String name = parts.length > 1 ? parts[1] : "Server";
            String uri = parts.length > 2 ? parts[2] : "";
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(16), dp(14), dp(16), dp(14));
            GradientDrawable cardBg = new GradientDrawable();
            cardBg.setColor(0x33FFFFFF);
            cardBg.setCornerRadius(dp(14));
            card.setBackground(cardBg);
            TextView title = text(name, 16, Color.WHITE, true);
            TextView detail = text(country + "  •  " + protocolOf(uri), 12, 0xFFD0C3C8, false);
            card.addView(title);
            LinearLayout.LayoutParams detailParams = new LinearLayout.LayoutParams(-2, -2);
            detailParams.topMargin = dp(5);
            card.addView(detail, detailParams);
            TextView remove = text("REMOVE", 11, 0xFFFF5475, true);
            remove.setGravity(Gravity.END);
            card.addView(remove);
            remove.setOnClickListener(v -> {
                Set<String> updated = new HashSet<>(getPreferences(MODE_PRIVATE)
                        .getStringSet(SERVERS, Collections.emptySet()));
                updated.remove(entry);
                getPreferences(MODE_PRIVATE).edit().putStringSet(SERVERS, updated).apply();
                refreshServers();
            });
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(-1, -2);
            cardParams.bottomMargin = dp(10);
            serverList.addView(card, cardParams);
        }
    }

    private String protocolOf(String uri) {
        int colon = uri.indexOf(':');
        if (colon <= 0) return "CONFIG";
        return uri.substring(0, colon).toUpperCase();
    }

    @Override
    protected void onDestroy() {
        if (backgroundAnimator != null) backgroundAnimator.cancel();
        super.onDestroy();
    }
}
