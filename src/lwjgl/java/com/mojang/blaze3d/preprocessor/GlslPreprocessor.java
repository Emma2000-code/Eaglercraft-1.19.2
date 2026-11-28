package com.mojang.blaze3d.preprocessor;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public abstract class GlslPreprocessor {
    private static final Pattern IMPORT = Pattern.compile("#moj_import\\s+([<\"])([^>\"]+)[>\"]");

    public abstract String applyImport(boolean quoted, String path);

    public String process(String source) {
        String current = source;
        for (int pass = 0; pass < 64; ++pass) {
            Matcher matcher = IMPORT.matcher(current);
            if (!matcher.find()) return current;
            StringBuffer expanded = new StringBuffer();
            do {
                String replacement = applyImport(matcher.group(1).equals("\""), matcher.group(2));
                matcher.appendReplacement(expanded, Matcher.quoteReplacement(replacement == null ? "" : process(replacement)));
            } while (matcher.find());
            matcher.appendTail(expanded);
            if (expanded.toString().equals(current)) return current;
            current = expanded.toString();
        }
        throw new IllegalStateException("GLSL import nesting exceeds 64 levels");
    }
}
