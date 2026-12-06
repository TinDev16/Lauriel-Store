package com.lauriel.store.service;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import javax.imageio.ImageIO;

public final class DashboardChartRenderer {

    private static final int WIDTH = 1120;
    private static final int HEIGHT = 380;
    private static final int LEFT = 90;
    private static final int RIGHT = 28;
    private static final int MAX_RANKED_SERIES = 15;
    private static final Color TEXT = Color.decode("#24364b");
    private static final Color MUTED = Color.decode("#52657c");
    private static final Color GRID = Color.decode("#dce6ef");
    private static final List<String> PALETTE = List.of(
        "#2563eb", "#10b981", "#d97706", "#dc2626", "#7c3aed",
        "#0891b2", "#db2777", "#65a30d", "#ea580c", "#0f766e",
        "#4f46e5", "#a16207", "#be123c", "#0284c7", "#9333ea"
    );
    private static final Font REGULAR = loadFont("/fonts/arial.ttf", Font.PLAIN);
    private static final Font BOLD = loadFont("/fonts/arialbd.ttf", Font.BOLD);

    public record Image(String src, int visibleRankedRows, int totalRankedRows) {}
    private record Series(String label, Color color, double[] amounts) {}
    private record Chart(List<String> labels, List<Series> series, boolean legend,
                         int visibleRankedRows, int totalRankedRows) {}

    private DashboardChartRenderer() {}

    static List<Image> render(DashboardStatisticsExport dashboard) throws IOException {
        List<Image> images = new ArrayList<>(4);
        for (int i = 0; i < dashboard.tables().size(); i++) {
            var table = dashboard.tables().get(i);
            images.add(render(i == 0 ? financial(table) : ranking(table, i)));
        }
        return List.copyOf(images);
    }

    private static Chart financial(DashboardStatisticsExport.Table table) {
        var labels = table.rows().stream().map(row -> row.getFirst().label())
            .map(label -> label.replaceFirst("^(\\d{2}/\\d{2})/\\d{4}$", "$1")
                .replaceFirst("^Tháng ", "T").replaceFirst("\\s*\\(Năm.*\\)$", "")
                .replaceFirst("^(T\\d{1,2})/\\d{4}$", "$1"))
            .toList();
        return new Chart(labels, List.of(
            new Series("Tổng thu", Color.decode("#3b82f6"), amounts(table.rows(), 1, false)),
            new Series("Lợi nhuận", Color.decode("#10b981"), amounts(table.rows(), 3, false)),
            new Series("Tổng chi", Color.decode("#ef4444"), amounts(table.rows(), 2, true))
        ), true, 0, 0);
    }

    private static Chart ranking(DashboardStatisticsExport.Table table, int index) {
        var rows = table.rows().stream().limit(MAX_RANKED_SERIES).toList();
        int amountColumn = table.columns().size() - 1;
        if (table.countLabel().isBlank()) {
            var labels = rows.stream().map(row -> row.get(2).label()).toList();
            var color = Color.decode(switch (index) {
                case 1 -> "#2563eb";
                case 2 -> "#0f9f83";
                default -> "#7c3aed";
            });
            return new Chart(labels,
                List.of(new Series(table.columns().getLast(), color, amounts(rows, amountColumn, false))),
                false, rows.size(), table.rows().size());
        }

        int firstPeriod = table.columns().contains("Danh mục") ? 4 : 3;
        var labels = table.columns().subList(firstPeriod, amountColumn).stream()
            .map(label -> label.replace("Tháng ", "T")).toList();
        List<Series> series = new ArrayList<>(rows.size());
        for (int i = 0; i < rows.size(); i++) {
            var row = rows.get(i);
            double[] values = new double[labels.size()];
            for (int period = 0; period < values.length; period++) {
                values[period] = amount(row.get(firstPeriod + period).amount());
            }
            series.add(new Series(row.get(2).label(), Color.decode(PALETTE.get(i)), values));
        }
        return new Chart(labels, series, true, rows.size(), table.rows().size());
    }

    private static double[] amounts(List<List<DashboardStatisticsExport.Cell>> rows, int column, boolean negative) {
        return rows.stream().mapToDouble(row -> {
            double value = amount(row.get(column).amount());
            return negative ? -Math.abs(value) : value;
        }).toArray();
    }

    private static double amount(BigDecimal amount) {
        return amount == null ? 0 : amount.doubleValue();
    }

    private static Font loadFont(String resource, int fallbackStyle) {
        try (var stream = DashboardChartRenderer.class.getResourceAsStream(resource)) {
            if (stream != null) return Font.createFont(Font.TRUETYPE_FONT, stream);
        } catch (IOException | FontFormatException ignored) {
            // Keep a usable chart if bundled fonts cannot be loaded.
        }
        return new Font("SansSerif", fallbackStyle, 14);
    }

    private static Image render(Chart chart) throws IOException {
        var image = new BufferedImage(WIDTH * 2, HEIGHT * 2, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.scale(2, 2);
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            graphics.setColor(Color.WHITE);
            graphics.fillRect(0, 0, WIDTH, HEIGHT);
            graphics.setColor(GRID);
            graphics.drawRoundRect(1, 1, WIDTH - 3, HEIGHT - 3, 16, 16);

            if (chart.labels().isEmpty() || chart.series().isEmpty()) {
                graphics.setColor(MUTED);
                graphics.setFont(BOLD.deriveFont(18f));
                drawCentered(graphics, "Không có dữ liệu trong kỳ đã chọn", WIDTH / 2.0, HEIGHT / 2.0);
            } else {
                drawPlot(graphics, chart);
            }
        } finally {
            graphics.dispose();
        }
        var bytes = new ByteArrayOutputStream();
        ImageIO.write(image, "png", bytes);
        return new Image("data:image/png;base64," + Base64.getEncoder().encodeToString(bytes.toByteArray()),
            chart.visibleRankedRows(), chart.totalRankedRows());
    }

    private static void drawPlot(Graphics2D graphics, Chart chart) {
        int legendRows = chart.legend() ? (chart.series().size() + 4) / 5 : 0;
        double top = 42;
        double bottom = HEIGHT - 48 - legendRows * 23;
        double width = WIDTH - LEFT - RIGHT;
        double minimum = 0;
        double maximum = 0;
        for (var series : chart.series()) {
            for (double amount : series.amounts()) {
                minimum = Math.min(minimum, amount);
                maximum = Math.max(maximum, amount);
            }
        }
        double step = tickStep(maximum - minimum);
        int lowerTick = (int) Math.floor(minimum / step);
        int upperTick = maximum == 0 && minimum == 0 ? 5
            : Math.max(lowerTick + 1, (int) Math.ceil(maximum / step));
        double axisMin = lowerTick * step;
        double axisMax = upperTick * step;
        double zero = position(0, axisMin, axisMax, top, bottom);

        graphics.setFont(BOLD.deriveFont(14f));
        graphics.setColor(MUTED);
        graphics.drawString("VND", LEFT, 26);

        graphics.setFont(REGULAR.deriveFont(14f));
        for (int tick = lowerTick; tick <= upperTick; tick++) {
            double value = tick * step;
            double y = position(value, axisMin, axisMax, top, bottom);
            graphics.setColor(tick == 0 ? Color.decode("#93a7bd") : GRID);
            graphics.setStroke(new BasicStroke(tick == 0 ? 1.5f : 1f));
            graphics.draw(new java.awt.geom.Line2D.Double(LEFT, y, LEFT + width, y));
            String label = moneyAxis(value);
            graphics.setColor(MUTED);
            graphics.drawString(label, LEFT - 12 - graphics.getFontMetrics().stringWidth(label), (float) y + 5);
        }

        int groupCount = chart.labels().size();
        int seriesCount = chart.series().size();
        double groupWidth = width / groupCount;
        double barSlot = Math.min(52, groupWidth * 0.78 / seriesCount);
        double barWidth = Math.max(barSlot * 0.84, 0.4);
        for (int group = 0; group < groupCount; group++) {
            double center = LEFT + groupWidth * (group + 0.5);
            double firstBar = center - seriesCount * barSlot / 2;
            for (int index = 0; index < seriesCount; index++) {
                var series = chart.series().get(index);
                double value = series.amounts()[group];
                if (value == 0) continue;
                double y = position(value, axisMin, axisMax, top, bottom);
                graphics.setColor(series.color());
                double x = firstBar + barSlot * index + (barSlot - barWidth) / 2;
                double height = Math.abs(zero - y);
                if (barWidth >= 4) graphics.fill(new RoundRectangle2D.Double(
                    x, Math.min(y, zero), barWidth, height, 4, 4));
                else graphics.fill(new Rectangle2D.Double(x, Math.min(y, zero), barWidth, height));
            }
        }

        graphics.setFont(BOLD.deriveFont(13f));
        graphics.setColor(TEXT);
        int labelStep = Math.max(1, (int) Math.ceil(groupCount / 16.0));
        for (int i = 0; i < groupCount; i += labelStep) {
            String label = fit(graphics, chart.labels().get(i), Math.max(46, groupWidth * labelStep - 8));
            drawCentered(graphics, label, LEFT + groupWidth * (i + 0.5), bottom + 22);
        }
        if (chart.legend()) drawLegend(graphics, chart.series(), bottom + 47);
    }

    private static void drawLegend(Graphics2D graphics, List<Series> series, double top) {
        int perLine = Math.min(5, series.size());
        double entryWidth = Math.min(198, (WIDTH - 60.0) / perLine);
        graphics.setFont(REGULAR.deriveFont(13f));
        for (int i = 0; i < series.size(); i++) {
            int entriesThisLine = Math.min(perLine, series.size() - (i / perLine) * perLine);
            double x = (WIDTH - entriesThisLine * entryWidth) / 2 + (i % perLine) * entryWidth;
            double y = top + (i / perLine) * 23;
            var item = series.get(i);
            graphics.setColor(item.color());
            graphics.fill(new RoundRectangle2D.Double(x + 8, y - 10, 13, 13, 4, 4));
            graphics.setColor(TEXT);
            graphics.drawString(fit(graphics, item.label(), entryWidth - 40), (float) x + 28, (float) y + 1);
        }
    }

    private static double tickStep(double span) {
        if (span <= 0) return 1;
        double desired = span / 5;
        double unit = Math.pow(10, Math.floor(Math.log10(desired)));
        double scaled = desired / unit;
        return Math.max(1, (scaled <= 1 ? 1 : scaled <= 2 ? 2 : scaled <= 5 ? 5 : 10) * unit);
    }

    private static double position(double value, double min, double max, double top, double bottom) {
        return bottom - (value - min) * (bottom - top) / (max - min);
    }

    private static String moneyAxis(double amount) {
        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"));
        formatter.setMaximumFractionDigits(1);
        double magnitude = Math.abs(amount);
        if (magnitude >= 1_000_000_000) return formatter.format(amount / 1_000_000_000) + " tỷ";
        if (magnitude >= 1_000_000) return formatter.format(amount / 1_000_000) + " tr";
        if (magnitude >= 1_000) return formatter.format(amount / 1_000) + " nghìn";
        return formatter.format(amount);
    }

    private static String fit(Graphics2D graphics, String text, double availableWidth) {
        if (graphics.getFontMetrics().stringWidth(text) <= availableWidth) return text;
        int end = text.length();
        while (end > 0 && graphics.getFontMetrics().stringWidth(text.substring(0, end) + "…") > availableWidth) {
            end = text.offsetByCodePoints(end, -1);
        }
        return text.substring(0, end) + "…";
    }

    private static void drawCentered(Graphics2D graphics, String text, double x, double y) {
        graphics.drawString(text, (float) (x - graphics.getFontMetrics().stringWidth(text) / 2.0), (float) y);
    }
}
