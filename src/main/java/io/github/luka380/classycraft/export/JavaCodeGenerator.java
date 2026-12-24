package io.github.luka380.classycraft.export;

import io.github.luka380.classycraft.repository.Project;
import io.github.luka380.classycraft.repository.element.Interclass;
import java.util.ArrayList;
import java.util.List;

/** Turns a project into Java source code. Nothing is written to disk here. */
public class JavaCodeGenerator {

    /** Generates one file for every class, interface and enum in the project. */
    public List<SourceFile> generate(Project project) throws CodeProblemsException {
        TypeResolver resolver = new TypeResolver(new PackageNames(project).asMap());
        ProjectAnalyzer analyzer = new ProjectAnalyzer(resolver, project);
        List<ClassModel> models = new ArrayList<>();
        try {
            for (Interclass interclass : ProjectAnalyzer.parentsFirst(project)) {
                models.add(analyzer.analyze(interclass));
            }
        } catch (ProjectAnalyzer.TooLargeException e) {
            throw new CodeProblemsException(List.of(e.getMessage()));
        }
        if (!analyzer.getProblems().isEmpty()) {
            throw new CodeProblemsException(analyzer.getProblems());
        }
        return models.stream().map(model -> new ClassWriter(model, resolver).write()).toList();
    }
}
