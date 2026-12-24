package io.github.luka380.classycraft.export;

import java.util.List;

/** The diagrams describe something that Java would not compile. */
public class CodeProblemsException extends Exception {

    private static final int SHOWN = 12;

    private final List<String> problems;

    CodeProblemsException(List<String> problems) {
        super(describe(problems));
        this.problems = List.copyOf(problems);
    }

    public List<String> getProblems() {
        return problems;
    }

    private static String describe(List<String> problems) {
        String text = String.join("\n", problems.subList(0, Math.min(SHOWN, problems.size())));
        return problems.size() > SHOWN ? text + "\n... and " + (problems.size() - SHOWN) + " more" : text;
    }
}
