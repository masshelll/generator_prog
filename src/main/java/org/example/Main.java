package org.example;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Main {
    public static void main(String[] args) {
        List<String> words = List.of("one", "two", "three", "four", "five", "six");
        Generator generator = new Generator(words);
        generator.generate();
    }
}