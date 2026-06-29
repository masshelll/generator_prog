package org.example;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Generator {
    private final List<String> sourceWords;
    private final Random random;

    public Generator(List<String> sourceWords) {
        this.sourceWords = sourceWords;
        this.random = new Random();
    }

    public void generate() {
        int minLen = sourceWords.stream().mapToInt(String::length).min().orElse(0);
        int maxLen = sourceWords.stream().mapToInt(String::length).max().orElse(0);

        String[] operators = {">", "<", ">=", "<=", "==", "!="};

        String chosenOperator = "";
        int chosenLength = 0;
        List<String> filteredWords = new ArrayList<>();

        int attempts = 0;
        while (attempts < 1000) {
            String op = operators[random.nextInt(operators.length)];
            int len = minLen + random.nextInt(maxLen - minLen + 1);
            List<String> tempFiltered = new ArrayList<>();
            for (String w : sourceWords) {
                if (compare(w.length(), op, len)) {
                    tempFiltered.add(w);
                }
            }

            if (tempFiltered.size() == 3 || tempFiltered.size() == 4) {
                chosenOperator = op;
                chosenLength = len;
                filteredWords = tempFiltered;
                break;
            }
            attempts++;
        }

        if (filteredWords.isEmpty()) {
            System.out.println("Не удалось подобрать фильтр.");
            return;
        }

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

        String mutated1 = applyMutation(finalWords.get(0), sumLength);
        String mutated2 = applyMutation(finalWords.get(1), sumLength);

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
        System.out.println("function() — " + getFunctionDescription(sumLength) + ".");
        System.out.println();
        System.out.println("ПРАВИЛЬНЫЙ ОТВЕТ");
        System.out.println(correctAnswer);
    }

    private String applyMutation(String word, int sumLength) {
        if (sumLength == 9) {
            return word.replaceAll("(.)(.)$", "$2$1");
        } else if (sumLength < 9) {
            return word.replaceAll("(.)(.)$", "$1$1$2");
        } else {
            return word.replaceAll("^(.)(.)(.)", "$1$2");
        }
    }

    private String getFunctionDescription(int sumLength) {
        if (sumLength == 9) {
            return "меняет местами два последних символа";
        } else if (sumLength < 9) {
            return "удваивает предпоследний символ";
        } else {
            return "удаляет третий символ строки";
        }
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
}
