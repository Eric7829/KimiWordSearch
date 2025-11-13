import java.io.*;
import java.util.*;

public class WordSearchGreedy {
   private char[][] solutionGrid;
   private boolean[][] highlightMask;
   private int numRows;
   private int numCols;
   private File inputFile;
   private String solutionFileName;
   private String puzzleFileName;
   private ArrayList<String> unplacedWords;
   
   private static final int[][] OFFSETS = {
           { 1, 0}, { -1, 0}, { -1, 1}, { 1, -1},
           { 0, 1}, { 1, 1}, { -1, -1}, { 0, -1}
   };
   
   /**
    * Constructor for WordSearchGreedy
    * @param inputFile The file containing the word list
    * @param rows Number of rows in the grid
    * @param cols Number of columns in the grid
    * @param solutionFileName Name of the solution output file
    * @param puzzleFileName Name of the puzzle output file
    */
   public WordSearchGreedy(File inputFile, int rows, int cols, String solutionFileName, String puzzleFileName) {
       this.inputFile = inputFile;
       this.numRows = rows;
       this.numCols = cols;
       this.solutionFileName = solutionFileName;
       this.puzzleFileName = puzzleFileName;
       this.unplacedWords = new ArrayList<>();
       this.solutionGrid = new char[numRows][numCols];
       this.highlightMask = new boolean[numRows][numCols];
       
       // Initialize grid with spaces
       for (int r = 0; r < numRows; r++) {
           for (int c = 0; c < numCols; c++) {
               solutionGrid[r][c] = ' ';
           }
       }
   }
   
   /**
    * Main method for begin the word search generation
    */
   public void begin() {
       try {
           // Read words from file
           ArrayList<String> words = readWordsFromFile();
           
           // Sort words by length (longest first)
           words.sort((a, b) -> Integer.compare(b.length(), a.length()));
           
           // Place first word
           if (!words.isEmpty()) {
               placeFirstWord(words.get(0));
           }
           
           // Place remaining words
           for (int i = 1; i < words.size(); i++) {
               String word = words.get(i);
               boolean placed = false;
               int attempts = 0;
               int maxAttempts = 1000;
               
               while (!placed && attempts < maxAttempts) {
                   int[] anchor = findAnchor(word);
                   if (tryPlaceWord(word, anchor)) {
                       placed = true;
                   }
                   attempts++;
               }
               
               if (!placed) {
                   unplacedWords.add(word);
               }
           }
           
           // Write solution file
           writeSolutionFile();
           
           // Write puzzle file (with random letters filling empty spaces)
           writePuzzleFile();
           
           // Print status
           if (!unplacedWords.isEmpty()) {
               System.out.println("Warning: Some words could not be placed: " + unplacedWords);
           }
           
       } catch (IOException e) {
           System.err.println("Error during word search generation: " + e.getMessage());
           e.printStackTrace();
       }
   }
   
   /**
    * Reads words from the input file
    * @return ArrayList of words (converted to uppercase)
    * @throws IOException if file reading fails
    */
   private ArrayList<String> readWordsFromFile() throws IOException {
       ArrayList<String> words = new ArrayList<>();
       try (Scanner scanner = new Scanner(inputFile)) {
           while (scanner.hasNextLine()) {
               String word = scanner.nextLine().trim().toUpperCase();
               if (!word.isEmpty()) {
                   words.add(word);
               }
           }
       }
       return words;
   }
   
   /**
    * Writes the solution grid to a file (spaces for empty cells)
    * @throws IOException if file writing fails
    */
   private void writeSolutionFile() throws IOException {
       try (PrintWriter writer = new PrintWriter(new FileWriter(solutionFileName))) {
           for (int r = 0; r < numRows; r++) {
               for (int c = 0; c < numCols; c++) {
                   writer.print(solutionGrid[r][c]);
                   if (c < numCols - 1) {
                       writer.print("");
                   }
               }
               writer.println();
           }
       }
   }
   
   /**
    * Writes the puzzle grid to a file (random letters for empty cells)
    * @throws IOException if file writing fails
    */
   private void writePuzzleFile() throws IOException {
       Random rand = new Random();
       try (PrintWriter writer = new PrintWriter(new FileWriter(puzzleFileName))) {
           for (int r = 0; r < numRows; r++) {
               for (int c = 0; c < numCols; c++) {
                   char ch = solutionGrid[r][c];
                   if (ch == ' ') {
                       ch = (char) ('A' + rand.nextInt(26));
                   }
                   writer.print(ch);
                   if (c < numCols - 1) {
                       writer.print("");
                   }
               }
               writer.println();
           }
       }
   }
   
   public static void main(String[] args) {
    //Nothing Required Here LOL
   }
   public void placeFirstWord(String word) {
       if (numCols >= numRows) {
           int start = (numCols - word.length()) / 2;
           for (int i = 0; i < word.length(); i++) {
               if (start + i < numCols) {
                   solutionGrid[numRows / 2][start + i] = word.charAt(i);
               }
           }
       } else {
           int start = (numRows - word.length()) / 2;
           for (int i = 0; i < word.length(); i++) {
               if (start + i < numRows) {
                   solutionGrid[start + i][numCols / 2] = word.charAt(i);
               }
           }
       }
   }
   public int[] findAnchor(String word) {
       for (int r = 0; r < numRows; r++) {
           for (int c = 0; c < numCols; c++) {
               if (solutionGrid[r][c] == word.charAt(0)) {
                   return new int[]{r, c, 1};
               }
               if (solutionGrid[r][c] == word.charAt(word.length() - 1)) {
                   return new int[]{r, c, -1};
               }
           }
       }
       if (word.length() % 2 == 0) {
           for (int r = 0; r < numRows; r++) {
               if (solutionGrid[r][0] == ' ') {
                   return new int[]{r, 0, 0};
               }
           }
       }
       for (int c = numCols - 1; c >= 0; c--) {
           if (solutionGrid[numRows - 1][c] == ' ') {
               return new int[]{numRows - 1, c, 0};
           }
       }
       return new int[]{0, 0, 0};
   }
   public boolean tryPlaceWord(String word, int[] anchor) {
       if (anchor[2] == -1) {
           word = new StringBuilder(word).reverse().toString();
       }
       for (int d = 0; d < 8; d++) {
           int r = anchor[0];
           int c = anchor[1];
           boolean valid = true;
           int matched = 0;
           for (int i = 0; i < word.length(); i++) {
               if (r >= 0 && r < numRows && c >= 0 && c < numCols) {
                   char ch = word.charAt(matched);
                   if (ch == solutionGrid[r][c] || solutionGrid[r][c] == ' ') {
                       r += OFFSETS[d][0];
                       c += OFFSETS[d][1];
                       matched++;
                   } else {
                       valid = false;
                       break;
                   }
               } else {
                   valid = false;
                   break;
               }
           }
           if (valid && matched == word.length()) {
               r = anchor[0];
               c = anchor[1];
               for (int i = 0; i < word.length(); i++) {
                   solutionGrid[r][c] = word.charAt(i);
                   r += OFFSETS[d][0];
                   c += OFFSETS[d][1];
               }
               return true;
           }
       }
       return false;
   }
}