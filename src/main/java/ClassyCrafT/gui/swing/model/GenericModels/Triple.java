package ClassyCrafT.gui.swing.model.GenericModels;

public class Triple<L, R, V> {
    private final Pair<Pair<L, R>, V> triple;

    public Triple(L left, R center, V right) {
        this.triple = new Pair<>(new Pair<>(left, center), right);
    }

    public L getLeft() {
        return triple.left.getLeft();
    }

    public R getCenter() {
        return triple.left.getRight();
    }

    public V getRight() {
        return triple.getRight();
    }
}
