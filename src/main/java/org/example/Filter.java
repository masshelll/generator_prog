package org.example;

import java.util.List;

public record Filter(String operator, int length, List<String> filteredWords) {
}
