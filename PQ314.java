import java.util.ArrayList;
import java.util.Comparator;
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
public class PQ314<E extends Comparable<? super E>> {
    private final ArrayList<E> con;


    public PQ314() {
        this.con = new ArrayList<>();
    }

    // method return true if the value has been added
    public boolean add(E val) {
        int index = get(val);
        if (index < 0) {
            return false;
        }
        con.add(index, val);

        return true;
    }

    // method return index to add
    public int get(E val) {
        int i = 0;
        while (i <= con.size() - 1 && val.compareTo(con.get(i)) < 0) {
            i++;

        }
        return i;
    }
   // method tha treturns the size
    public int size() {
        return con.size();
    }

    // method return  the value that has been removed
    public E pop() {
        return con.remove(con.size() - 1);
    }

 // to String method
    @Override
    public String toString() {
        return con.toString();
    }
}
