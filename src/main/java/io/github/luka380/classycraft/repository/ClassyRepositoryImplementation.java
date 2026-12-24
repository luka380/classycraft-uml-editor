package io.github.luka380.classycraft.repository;

/** Keeps the model in memory. */
public class ClassyRepositoryImplementation implements ClassyRepository {

    private final ProjectExplorer projectExplorer = new ProjectExplorer();

    @Override
    public ProjectExplorer getProjectExplorer() {
        return projectExplorer;
    }
}
