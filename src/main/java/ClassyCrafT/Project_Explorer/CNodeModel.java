package ClassyCrafT.Project_Explorer;

import ClassyCrafT.Logger.Message;
import ClassyCrafT.Patterns.Subscriber_Publisher.AbstractPublisher;
import ClassyCrafT.Patterns.Subscriber_Publisher.Subscriber;
import ClassyCrafT.Patterns.Subscriber_Publisher.TransferObject;
import ClassyCrafT.gui.swing.controller.Utils;

import javax.swing.tree.MutableTreeNode;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class CNodeModel extends AbstractPublisher<CTreeNode, Subscriber<CTreeNode>> {
    public CTreeNodeComposite root;
    public CNodeModel(CTreeNodeComposite node) {
        this.root = node;
    }

    public void insertNodeInto(CTreeNode newChild, CTreeNodeComposite parent) {
        parent.addChild(newChild);
        publish(newChild);

        Message message = Utils.getMessageGenerator().generate(Message.Type.NOTIFICATION, "Child added", new Date());
        Utils.getMessageGenerator().publish(message);
    }

    public void removeNodeFromParent(CTreeNode node) {
        CTreeNodeComposite parentNode = (CTreeNodeComposite) node.getParent();
        parentNode.removeChild(node);
        publish(node);

        Message message = Utils.getMessageGenerator().generate(Message.Type.NOTIFICATION, "Child removed", new Date());
        Utils.getMessageGenerator().publish(message);
    }

    public void setName(CTreeNode node, String name) {
        node.setName(name);
        node.setName(name);
        publish(node);
    }
}
