package com.senolys.com3t.input.analysis.function.view;

import com.senolys.com3t.input.analysis.function.Function;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class SuffixText extends Function {

    public static final String NAME = "SUFFIXTEXT";

    public SuffixText() {
        super(NAME);
    }

    public SuffixText(String data) {
        super(NAME, data);
    }

    @Override
    public List<Object> evaluateData(Map<Object, LinkedList<String>> data) {
        List<Object> result = new ArrayList<>();
        String suffix = this.getData() != null ? this.getData() : "";

        for (Map.Entry<Object, LinkedList<String>> entry : data
                .entrySet()) {
            LinkedList<String> value = entry.getValue();
            for (String d : value) {
                result.add(d + suffix);
            }
        }
        return result;
    }
}
