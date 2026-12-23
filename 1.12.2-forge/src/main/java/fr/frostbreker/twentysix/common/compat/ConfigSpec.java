package fr.frostbreker.twentysix.common.compat;

import net.minecraftforge.common.config.Configuration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

/** Declares config values section by section and reads them from a Forge configuration file. */
public final class ConfigSpec {
    private final List<Consumer<Configuration>> readers;
    private boolean loaded;

    private ConfigSpec(List<Consumer<Configuration>> readers) {
        this.readers = readers;
    }

    public void load(java.io.File file) {
        Configuration config = new Configuration(file);
        config.load();
        this.readers.forEach(reader -> reader.accept(config));
        this.loaded = true;
        if (config.hasChanged()) {
            config.save();
        }
    }

    public boolean isLoaded() {
        return this.loaded;
    }

    public static class Value<T> {
        private T value;

        Value(T value) {
            this.value = value;
        }

        public T get() {
            return this.value;
        }
    }

    public static final class BooleanValue extends Value<Boolean> {
        BooleanValue(boolean value) {
            super(value);
        }
    }

    public static final class IntValue extends Value<Integer> {
        IntValue(int value) {
            super(value);
        }
    }

    public static final class Builder {
        private final List<Consumer<Configuration>> readers = new ArrayList<>();
        private String section = Configuration.CATEGORY_GENERAL;
        private String comment = "";

        public Builder comment(String text) {
            this.comment = text;
            return this;
        }

        public Builder push(String name) {
            this.section = name;
            String text = this.takeComment();
            this.readers.add(config -> config.addCustomCategoryComment(name, text));
            return this;
        }

        public void pop() {
            this.section = Configuration.CATEGORY_GENERAL;
        }

        private String takeComment() {
            String text = this.comment;
            this.comment = "";
            return text;
        }

        public BooleanValue define(String key, boolean fallback) {
            BooleanValue result = new BooleanValue(fallback);
            String in = this.section;
            String text = this.takeComment();
            this.readers.add(config -> ((Value<Boolean>) result).value = config.getBoolean(key, in, fallback, text));
            return result;
        }

        public IntValue defineInRange(String key, int fallback, int min, int max) {
            IntValue result = new IntValue(fallback);
            String in = this.section;
            String text = this.takeComment();
            this.readers.add(config -> ((Value<Integer>) result).value = config.getInt(key, in, fallback, min, max, text));
            return result;
        }

        public Value<List<String>> defineList(String key) {
            Value<List<String>> result = new Value<>(new ArrayList<>());
            String in = this.section;
            String text = this.takeComment();
            this.readers.add(config -> result.value = Arrays.asList(config.getStringList(key, in, new String[0], text)));
            return result;
        }

        public ConfigSpec build() {
            return new ConfigSpec(this.readers);
        }
    }
}
