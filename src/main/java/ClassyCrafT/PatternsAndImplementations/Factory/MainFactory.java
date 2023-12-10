package ClassyCrafT.PatternsAndImplementations.Factory;

public class MainFactory {

    public AbstractCNodeFactory getFactory(Type type) {
        switch (type) {
            case PACKAGE:
                return new PackageFactory();
            case DIAGRAM:
                return new DiagramFactory();
            case PROJECT:
                return new ProjectFactory();
            case CLASS:
                return new ClassFactory();
            case INTERFACE:
                return new InterfaceFactory();
            case ENUM:
                return new EnumFactory();
            case CONNECTION:
                return new ConnectionFactory();
        }
        return null;
    }

    public enum Type {
        PACKAGE,
        DIAGRAM,
        PROJECT,
        CLASS,
        INTERFACE,
        ENUM,
        CONNECTION
    }
}
