package org.example;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Generator {
    private final List<String> sourceWords;
    private final Random random;
    private final List<MutationOption> allMutations;

    public Generator(List<String> sourceWords) {
        this.sourceWords = sourceWords;
        this.random = new Random();
        this.allMutations = loadMutations("mutations.csv");
    }

    public void generate() {
        int minLen = sourceWords.stream().mapToInt(String::length).min().orElse(0);
        int maxLen = sourceWords.stream().mapToInt(String::length).max().orElse(0);

        String[] operators = {">", "<", ">=", "<=", "==", "!="};

        String chosenOperator = "";
        int chosenLength = 0;
        List<String> filteredWords = new ArrayList<>();

        List<Filter> validOptions = new ArrayList<>();

        for (String op : operators) {
            for (int len = minLen; len <= maxLen; len++) {
                List<String> tempFiltered = new ArrayList<>();
                for (String w : sourceWords) {
                    if (compare(w.length(), op, len)) {
                        tempFiltered.add(w);
                    }
                }
                if (tempFiltered.size() == 3 || tempFiltered.size() == 4) {
                    validOptions.add(new Filter(op, len, tempFiltered));
                }
            }
        }

        if (validOptions.isEmpty()) {
            System.out.println("Не удалось подобрать фильтр.");
            return;
        }

        Filter chosenOption = validOptions.get(random.nextInt(validOptions.size()));

        chosenOperator = chosenOption.operator();
        chosenLength = chosenOption.length();
        filteredWords = chosenOption.filteredWords();

        String limitOrSkip = random.nextBoolean() ? "limit" : "skip";
        int limitOrSkipValue = 0;
        List<String> finalWords = new ArrayList<>();

        int countAfterFilter = filteredWords.size();

        if (limitOrSkip.equals("limit")) {
            limitOrSkipValue = 2;
            finalWords = filteredWords.subList(0, 2);
        } else {
            if (countAfterFilter == 3) {
                limitOrSkipValue = 1;
                finalWords = filteredWords.subList(1, 3);
            } else {
                limitOrSkipValue = 2;
                finalWords = filteredWords.subList(2, 4);
            }
        }

        int sumLength = finalWords.get(0).length() + finalWords.get(1).length();

        String requiredCategory;
        if (sumLength == 9) {
            requiredCategory = "SWAP";
        } else if (sumLength < 9) {
            requiredCategory = "DOUBLE";
        } else {
            requiredCategory = "DELETE";
        }

        List<MutationOption> candidates = new ArrayList<>();
        for (MutationOption opt : allMutations) {
            if (opt.name().equalsIgnoreCase(requiredCategory)) {
                candidates.add(opt);
            }
        }

        if (candidates.isEmpty()) {
            System.out.println("Ошибка");
            return;
        }

        MutationOption chosenMutation = candidates.get(random.nextInt(candidates.size()));

        String mutated1 = chosenMutation.apply(finalWords.get(0));
        String mutated2 = chosenMutation.apply(finalWords.get(1));
        List<String> resultList = new ArrayList<>(List.of(mutated1, mutated2));
        Collections.sort(resultList);

        String correctAnswer = resultList.get(0) + resultList.get(1);

        List<String> quotedWords = sourceWords.stream().map(w -> "\"" + w + "\"").toList();
        String wordsString = String.join(", ", quotedWords);

        System.out.println("Напишите результат выполнения кода:");
        System.out.println();
        System.out.println("Stream.of(" + wordsString + ")");
        System.out.println("  .filter(s -> s.length() " + chosenOperator + " " + chosenLength + ")");
        System.out.println("  ." + limitOrSkip + "(" + limitOrSkipValue + ")");
        System.out.println("  .map(s -> s.function())");
        System.out.println("  .sorted()");
        System.out.println("  .forEachOrdered(System.out::print);");
        System.out.println();
        System.out.println("function() — " + chosenMutation.description() + ".");
        System.out.println();
        System.out.println("ПРАВИЛЬНЫЙ ОТВЕТ");
        System.out.println(correctAnswer);
    }

    private boolean compare(int length, String operator, int value) {
        return switch (operator) {
            case ">" -> length > value;
            case "<" -> length < value;
            case ">=" -> length >= value;
            case "<=" -> length <= value;
            case "==" -> length == value;
            case "!=" -> length != value;
            default -> false;
        };
    }

    private List<MutationOption> loadMutations(String filePath) {
        List<MutationOption> list = new ArrayList<>();
        try {
            List<String> lines = Files.readAllLines(Paths.get(filePath));
            for (String line : lines) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split(";");
                if (parts.length == 4) {
                    list.add(new MutationOption(
                            parts[0].trim(),
                            parts[1].trim(),
                            parts[2].trim(),
                            parts[3].trim()
                    ));
                }
            }
        } catch (IOException e) {
            System.out.println("Файл mutations.csv не найден.");
        }
        return list;
    }
}