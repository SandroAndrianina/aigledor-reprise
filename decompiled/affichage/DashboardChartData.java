/*
 * Decompiled with CFR 0.152.
 */
package affichage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DashboardChartData {
    private final List<Item> items = new ArrayList<Item>();

    public DashboardChartData addItem(String label, double value, String color) {
        return this.addItem(label, value, color, null);
    }

    public DashboardChartData addItem(String label, double value, String color, String displayValue) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0.0) {
            throw new IllegalArgumentException("La valeur du graphique doit etre positive et finie");
        }
        this.items.add(new Item(label, value, color, displayValue));
        return this;
    }

    public List<Item> getItems() {
        return Collections.unmodifiableList(this.items);
    }

    public static final class Item {
        private final String label;
        private final double value;
        private final String color;
        private final String displayValue;

        private Item(String label, double value, String color, String displayValue) {
            this.label = label;
            this.value = value;
            this.color = color;
            this.displayValue = displayValue;
        }

        public String getLabel() {
            return this.label;
        }

        public double getValue() {
            return this.value;
        }

        public String getColor() {
            return this.color;
        }

        public String getDisplayValue() {
            return this.displayValue;
        }
    }
}

