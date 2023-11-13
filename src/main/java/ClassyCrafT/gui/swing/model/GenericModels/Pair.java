package ClassyCrafT.gui.swing.model.GenericModels;

public class Pair<L, R> {

    protected final L left;
    protected final R right;

    public Pair(L left, R right) {
        this.left = left;
        this.right = right;
    }

    public L getLeft() {
        return left;
    }

    public R getRight() {
        return right;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Pair))
            return false;

        Pair<L, R> pair = (Pair<L, R>) o;
        return this.left.equals(pair.getLeft()) && this.right.equals(pair.getRight());
    }
}