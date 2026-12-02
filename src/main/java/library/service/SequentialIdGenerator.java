package library.service;

import library.util.Require;

/** "L1", "L2", ... şeklinde sıralı id üretir. */
public class SequentialIdGenerator implements IdGenerator {

    private final String prefix;
    private long counter = 0;

    public SequentialIdGenerator(String prefix) {
        this.prefix = Require.text(prefix, "Id öneki");
    }

    @Override
    public String nextId() {
        counter++;
        return prefix + counter;
    }
}
