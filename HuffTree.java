import java.io.IOException;
import java.io.OutputStream;
import java.util.HashMap;
/*  Student information for assignment:
 *
 *  On <MY> honor, <Aanya > and <NAME2), this programming assignment is <MY|OUR> own work
 *  and <I|WE> have not provided this code to any other student.
 *
 *  Number of slip days used:
 *
 *  Student 1 (Student whose Canvas account is being used)
 *  UTEID: ag87979
 *  email address: aanyag@utexas.edu
 *  Grader name: Alisha/Jyotsana
 *
 *  Student 2
 *  UTEID:
 *  email address:
 *
 */
public class HuffTree {
    private int[] freqs;
    public PQ314<TreeNode> priorityQ;
    private TreeNode root;
    private TreeNode currNode;
    private int counter;
    private final int BITS = 256;
    private final int BITS_PER_INT = 32;
    private final int EXTRA_BIT = 9;

    // construcotr for the decompression
    public HuffTree(BitInputStream in) throws IOException {

        root = stfUncompress(in);
    }

    // constructor for the compression
    public HuffTree(int[] freqs) {

        priorityQ = new PQ314<>();

        for (int i = 0; i < freqs.length; i++) {

            if (freqs[i] != 0) {
                counter++;
                TreeNode tn = new TreeNode(i, freqs[i]);
                priorityQ.add(tn);
            }
        }
        TreeNode pseudo = new TreeNode(IHuffConstants.PSEUDO_EOF, 1);
        counter++;
        priorityQ.add(pseudo);

        while (!(priorityQ.size() < 2)) {
            counter++;
            TreeNode tn1 = priorityQ.pop(); // null pointer
            TreeNode tn2 = priorityQ.pop();
            int sum = tn1.getFrequency() + tn2.getFrequency();
            TreeNode tn0 = new TreeNode(tn1, sum, tn2);
            priorityQ.add(tn0);
        }
        this.root = priorityQ.pop();

    }


    public HashMap<Integer, String> huffMapMethod() {
        huffMapHelp(root, "");
        return hm;
    }

    HashMap<Integer, String> hm = new HashMap<>();

    // method that creates a Huffman Hash Map from the Huffman Tree
    private void huffMapHelp(TreeNode current, String path) {
        if (current.isLeaf()) {
            hm.put(current.getValue(), path);
        } else {
            huffMapHelp(current.getLeft(), path + "0");
            huffMapHelp(current.getRight(), path + "1");
        }
    }

    // method that returns the size of the tree
    public int tSize() {
        return counter;
    }

    // method that flattens the tree
    public String flat(OutputStream out) {
        StringBuilder sb = new StringBuilder();
        BitOutputStream bo = new BitOutputStream(out);
        flatHelp(sb, root, bo);
        return sb.toString();
    }

    // helper method to flatten the tree
    private void flatHelp(StringBuilder sb, TreeNode curr, BitOutputStream bo) {

        if (curr.isLeaf()) {
            bo.writeBits(1, 1);
            bo.writeBits(EXTRA_BIT, curr.getValue());

        } else {
            bo.writeBits(1, 0);
            flatHelp(sb, curr.getLeft(), bo);
            flatHelp(sb, curr.getRight(), bo);
        }

    }

    // method to decompress for SCF type
    public HuffTree scfUncompress(BitInputStream in, BitOutputStream bo ) throws IOException {
        freqs = new int[BITS];
        int scfBits = 0;
        for (int i = 0; i < freqs.length; i++) {
            scfBits += in.readBits(BITS_PER_INT);
            freqs[i] += scfBits;
        }
        HuffTree ht = new HuffTree(in);
        return ht;
    }

    // method to decompress for STF type
    public TreeNode stfUncompress(BitInputStream in) throws IOException {
        BitInputStream bitI = new BitInputStream(in);
        bitI.readBits(IHuffConstants.BITS_PER_INT);
        BitInputStream bitIn = new BitInputStream(in);

        root = stfHelp(bitIn);
        return root;
    }

    // helper method to decompress for STF type
    private TreeNode stfHelp(BitInputStream bitIn) throws IOException {
        int bit = bitIn.readBits(1);
        if (bit == 0) {
            TreeNode internal = new TreeNode(-1, 1);
            TreeNode intLeft = stfHelp(bitIn);
            internal.setLeft(intLeft);
            TreeNode intRight = stfHelp(bitIn);
            internal.setRight(intRight);
            return internal;
        } else if (bit == 1) {
            int leafBit = bitIn.readBits(EXTRA_BIT);
            TreeNode leaf = new TreeNode(leafBit, 1);
            return leaf;
        } else {
            throw new IOException("STF uncompress not implemented correctly");
        }
    }

    public void decompressHelper() {
        currNode = root;
    }

    // method to traverse the tree
    public int traverse(int bit) {
        if (bit == 0) {
            currNode = currNode.getLeft();
        } else if (bit == 1) {
            currNode = currNode.getRight();
        }

        if (currNode.isLeaf()) {
            int val = currNode.getValue();
            currNode = root;
            return val;
        }
        return -1;
    }


    // method return the height of the tree
    public int getLeaves() {
        return (counter + 1) / 2;
    }

}
