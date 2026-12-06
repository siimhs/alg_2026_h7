/*
 * The solution (the Huffman tree, constructor, bitLength, encode and decode)
 * was written by Claude Opus 5.5 (Anthropic), an AI assistant, via Claude
 * Code, at the request of the student. The class skeleton and method
 * signatures are from the course template.
 */

import java.util.*;

/**
 * Prefix codes and Huffman tree.
 * Tree depends on source data.
 */
public class Huffman {

   /** Huffman tree node; leaves hold a symbol. */
   private static class Node {
      final int freq;
      final byte symbol;
      final Node left, right;

      Node (byte symbol, int freq) {
         this.symbol = symbol;
         this.freq = freq;
         this.left = null;
         this.right = null;
      }

      Node (Node left, Node right) {
         this.symbol = 0;
         this.freq = left.freq + right.freq;
         this.left = left;
         this.right = right;
      }

      boolean isLeaf() {
         return left == null;
      }
   }

   private final Node root;
   /** Code of each byte value (index = byte & 0xFF), null if unused. */
   private final String[] codes = new String[256];
   private int bitLength;

   /** Constructor to build the Huffman code for a given bytearray.
    * @param original source data
    */
   Huffman (byte[] original) {
      if (original == null)
         throw new RuntimeException ("Source data must not be null");
      int[] freq = new int[256];
      for (byte b : original)
         freq[b & 0xFF]++;

      PriorityQueue<Node> queue = new PriorityQueue<Node> (256,
         new Comparator<Node>() {
            public int compare (Node a, Node b) {
               return Integer.compare (a.freq, b.freq);
            }
         });
      for (int i = 0; i < 256; i++)
         if (freq[i] > 0)
            queue.add (new Node ((byte) i, freq[i]));

      if (queue.isEmpty()) {
         root = null;
         return;
      }
      while (queue.size() > 1)
         queue.add (new Node (queue.poll(), queue.poll()));
      root = queue.poll();

      if (root.isLeaf())
         codes[root.symbol & 0xFF] = "0"; // single symbol still needs 1 bit
      else
         buildCodes (root, "");
   }

   private void buildCodes (Node node, String prefix) {
      if (node.isLeaf()) {
         codes[node.symbol & 0xFF] = prefix;
         return;
      }
      buildCodes (node.left, prefix + "0");
      buildCodes (node.right, prefix + "1");
   }

   /** Length of encoded data in bits.
    * @return number of bits
    */
   public int bitLength() {
      return bitLength;
   }


   /** Encoding the byte array using this prefixcode.
    * @param origData original data
    * @return encoded data
    */
   public byte[] encode (byte [] origData) {
      StringBuilder bits = new StringBuilder();
      for (byte b : origData) {
         String code = codes[b & 0xFF];
         if (code == null)
            throw new RuntimeException ("Byte " + b + " is not in the code");
         bits.append (code);
      }
      bitLength = bits.length();
      byte[] result = new byte[(bitLength + 7) / 8];
      for (int i = 0; i < bitLength; i++)
         if (bits.charAt (i) == '1')
            result[i / 8] |= 1 << (7 - i % 8);
      return result;
   }

   /** Decoding the byte array using this prefixcode.
    * @param encodedData encoded data
    * @return decoded data (hopefully identical to original)
    */
   public byte[] decode (byte[] encodedData) {
      List<Byte> result = new ArrayList<Byte>();
      Node node = root;
      for (int i = 0; i < bitLength; i++) {
         if (!root.isLeaf()) {
            boolean one = (encodedData[i / 8] >> (7 - i % 8) & 1) == 1;
            node = one ? node.right : node.left;
         }
         if (node.isLeaf()) {
            result.add (node.symbol);
            node = root;
         }
      }
      byte[] decoded = new byte[result.size()];
      for (int i = 0; i < decoded.length; i++)
         decoded[i] = result.get (i);
      return decoded;
   }

   /** Main method. */
   public static void main (String[] params) {
      String tekst = "AAAAAAAAAAAAABBBBBBCCCDDEEF";
      byte[] orig = tekst.getBytes();
      Huffman huf = new Huffman (orig);
      byte[] kood = huf.encode (orig);
      byte[] orig2 = huf.decode (kood);
      // must be equal: orig, orig2
      System.out.println (Arrays.equals (orig, orig2));
      int lngth = huf.bitLength();
      System.out.println ("Length of encoded data in bits: " + lngth);
   }
}
