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

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;

public class SimpleHuffProcessor implements IHuffProcessor {

    private IHuffViewer myViewer;
    private int headerFormat;
    private int[] freqs;
    private HuffTree hf;

    /**
     * Preprocess data so that compression is possible ---
     * count characters/create tree/store state so that
     * a subsequent call to compress will work. The InputStream
     * is <em>not</em> a BitInputStream, so wrap it int one as needed.
     *
     * @param in           is the stream which could be subsequently compressed
     * @param headerFormat a constant from IHuffProcessor that determines what kind of
     *                     header to use, standard count format, standard tree format, or
     *                     possibly some format added in the future.
     * @return number of bits saved by compression or some other measure
     * Note, to determine the number of
     * bits saved, the number of bits written includes
     * ALL bits that will be written including the
     * magic number, the header format number, the header to
     * reproduce the tree, AND the actual data.
     * @throws IOException if an error occurs while reading from the input file.
     */
    public int preprocessCompress(InputStream in, int headerFormat) throws IOException {
        freqs = new int[256];
        BitInputStream bs = new BitInputStream(in);
        int bit = bs.readBits(BITS_PER_WORD);
        int count = 0;
        while (bit != -1) {
            count += BITS_PER_WORD;
            freqs[bit]++;
            bit = bs.readBits(BITS_PER_WORD);
        }
        System.out.println("Before TREES");
        hf = new HuffTree(freqs);
        HashMap<Integer, String> hm = hf.huffMapMethod();
        int compressedBits = 0;
        System.out.println("AFTER TREES");
        if (headerFormat == STORE_COUNTS) {
            compressedBits = BITS_PER_INT + BITS_PER_INT + BITS_PER_INT * 256 + sumCompressed(freqs, hm);

        } else {
            compressedBits = BITS_PER_INT + BITS_PER_INT + (32 + hf.tSize() + 9 * (hf.getLeaves())) +
                    sumCompressed(freqs, hm);

        }
        in.close();
        return count - compressedBits;

    }

    public int sumCompressed(int[] freqs, HashMap<Integer, String> hm) {
        int sum = 0;
        for (int i = 0; i < freqs.length; i++) {
            if (hm.get(i) != null) {
                sum += freqs[i] * (hm.get(i).length());
            }
        }
        System.out.println(hm);
        sum += (hm.get(PSEUDO_EOF).length());
        return sum;
    }

    /**
     * Compresses input to output, where the same InputStream has
     * previously been pre-processed via <code>preprocessCompress</code>
     * storing state used by this call.
     * <br> pre: <code>preprocessCompress</code> must be called before this method
     *
     * @param in    is the stream being compressed (NOT a BitInputStream)
     * @param out   is bound to a file/stream to which bits are written
     *              for the compressed file (not a BitOutputStream)
     * @param force if this is true create the output file even if it is larger than the input file.
     *              If this is false do not create the output file if it is larger than the input file.
     * @return the number of bits written.
     * @throws IOException if an error occurs while reading from the input file or
     *                     writing to the output file.
     */

    public int compress(InputStream in, OutputStream out, boolean force) throws IOException {
        int counterC = 0;
        BitOutputStream bo = new BitOutputStream(out);
        bo.writeBits(BITS_PER_INT, MAGIC_NUMBER); //
        counterC += BITS_PER_INT;
        if (headerFormat == STORE_COUNTS) {
            bo.writeBits(BITS_PER_INT, STORE_COUNTS);
            counterC += BITS_PER_INT;
            for (int freq : freqs) {
                counterC += BITS_PER_INT;
                bo.writeBits(BITS_PER_INT, freq);
            }
        } else {
            counterC += 32;
            bo.writeBits(BITS_PER_INT, STORE_TREE);
            counterC += 32 + hf.tSize() + 9 * (hf.getLeaves());
            bo.writeBits(BITS_PER_INT, hf.tSize() + 9 * (hf.getLeaves()));
        }
        in.close();
        out.close();
        return counterC;

    }


    /**
     * Uncompress a previously compressed stream in, writing the
     * uncompressed bits/data to out.
     *
     * @param in  is the previously compressed data (not a BitInputStream)
     * @param out is the uncompressed file/stream
     * @return the number of bits written to the uncompressed file/stream
     * @throws IOException if an error occurs while reading from the input file or
     *                     writing to the output file.
     */

    public int uncompress(InputStream in, OutputStream out) throws IOException {
        freqs = new int[256];
        BitOutputStream bo = new BitOutputStream(out);
        BitInputStream bis = new BitInputStream(in);
        HuffTree ht = null;
        int counter = 0;
        if (headerFormat == STORE_COUNTS) {
            HuffTree htf = new HuffTree(bis);
            htf.scfUncompress(bis, bo);
            ht = new HuffTree(bis);

        } else {
            ht = new HuffTree(bis);
            ht.decompressHelper();
            boolean end = false;
            while (!end) {
                int bit = bis.readBits(1);
                int val = ht.traverse(bit);
                if (val != -1 && val != PSEUDO_EOF) {
                    bo.writeBits(8, val);
                    counter += 8;
                }
                if (val == PSEUDO_EOF) {
                    end = true;
                }
            }
            return counter;
        }

        in.close();
        out.close();
        throw new IOException("uncompress not implemented");

    }

    public void setViewer(IHuffViewer viewer) {
        System.out.println(" I HUFF VIEWER ");
        myViewer = viewer;
    }

    private void showString(String s) {
        if (myViewer != null) {
            myViewer.update(s);
        }
    }
}



