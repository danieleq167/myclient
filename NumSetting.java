package pl.client.setting;

public class NumSetting extends Setting {
    public double value;
    public final double min, max, step;

    public NumSetting(String name, double def, double min, double max, double step) {
        super(name);
        this.min = min; this.max = max; this.step = step;
        set(def);
    }

    public void set(double v) {
        v = Math.round(v / step) * step;
        value = Math.max(min, Math.min(max, v));
    }

    public void setFromRatio(double r) { set(min + (max - min) * Math.max(0, Math.min(1, r))); }
    public double ratio() { return (value - min) / (max - min); }
}
