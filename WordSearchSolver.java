import java.util.*;

public class WordSearchSolver {
    // Define offsets representing 8 search directions (up, up-right, right, down-right, down, down-left, left, up-left)
    private static final int[][] offsets = {
        {-1, 0}, {-1, 1}, {0, 1}, {1, 1},
        {1, 0}, {1, -1}, {0, -1}, {-1, -1}
    };

    private final int rows;
    private final int cols;
    private final char[][] letterMatrix;
    private final List<String> wordList;
    
    /**
     * Inner class to represent a found word with its location
     */
    public static class FoundWord {
        public String word;
        public int startRow;
        public int startCol;
        public int endRow;
        public int endCol;
        
        public FoundWord(String word, int startRow, int startCol, int endRow, int endCol) {
            this.word = word;
            this.startRow = startRow;
            this.startCol = startCol;
            this.endRow = endRow;
            this.endCol = endCol;
        }
    }
    
    /**
     * Constructor for WordSearchSolver
     * @param grid The puzzle grid
     * @param words List of words to search for
     */
    public WordSearchSolver(char[][] grid, List<String> words) {
        this.letterMatrix = grid;
        this.rows = grid.length;
        this.cols = grid[0].length;
        this.wordList = new ArrayList<>();
        
        // Convert all words to uppercase
        for (String word : words) {
            this.wordList.add(word.toUpperCase());
        }
    }


    /**
     * Main solve method - searches for all words and returns results
     * @return List of found words with their locations
     */
    public List<FoundWord> solve() {
        List<FoundWord> results = new ArrayList<>();
        
        // Sort word list by length (descending) for better performance
        wordList.sort((s1, s2) -> Integer.compare(s2.length(), s1.length()));
        
        // Start timing
        long startTime = System.nanoTime();
        
        // Search each word in the list
        for (String word : wordList) {
            FoundWord found = searchWord(word);
            if (found != null) {
                results.add(found);
            }
        }
        
        // End timing
        long endTime = System.nanoTime();
        long duration = endTime - startTime;
        System.out.println("Time taken to find all words: " + duration + " nanoseconds (" + 
                          (duration / 1_000_000.0) + " milliseconds)");
        
        return results;
    }


    /**
     * Search for a specific word in the matrix
     * @param word The word to search for
     * @return FoundWord object if found, null otherwise
     */
    private FoundWord searchWord(String word) {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                // If the first letter matches, try all directions
                if (letterMatrix[i][j] == word.charAt(0)) {
                    FoundWord found = searchInAllDirections(word, i, j);
                    if (found != null) {
                        return found;
                    }
                }
            }
        }
        return null;
    }


    /**
     * Search for a word in all 8 directions starting from the given position
     * @param word The word to search for
     * @param startX Starting row index
     * @param startY Starting column index
     * @return FoundWord object if found, null otherwise
     */
    private FoundWord searchInAllDirections(String word, int startX, int startY) {
        for (int[] offset : offsets) {
            int dx = offset[0];
            int dy = offset[1];

            if (searchInDirection(word, startX, startY, dx, dy)) {
                // Calculate end position
                int endX = startX + dx * (word.length() - 1);
                int endY = startY + dy * (word.length() - 1);
                
                return new FoundWord(word, startX, startY, endX, endY);
            }
        }
        return null;
    }


    /**
     * Search for a word in a specific direction
     * @param word The word to search for
     * @param x Starting row index
     * @param y Starting column index
     * @param dx Row direction offset
     * @param dy Column direction offset
     * @return true if the entire word is found in this direction
     */
    private boolean searchInDirection(String word, int x, int y, int dx, int dy) {
        int currentX = x;
        int currentY = y;

        // Check each character of the word
        for (int i = 1; i < word.length(); i++) {
            currentX += dx;
            currentY += dy;

            // Check if within matrix boundaries
            if (currentX < 0 || currentX >= rows || currentY < 0 || currentY >= cols) {
                return false;
            }

            // Check if characters match
            if (letterMatrix[currentX][currentY] != word.charAt(i)) {
                return false;
            }
        }

        return true;
    }
}
