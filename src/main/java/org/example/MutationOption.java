package org.example;

public record MutationOption(String name, String regex, String replacement, String description) {
    public String apply(String word) {
        return word.replaceAll(regex, replacement);
    }
}
