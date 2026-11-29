package sudoku.dao;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;

import sudoku.dao.exceptions.SudokuReadException;
import sudoku.dao.exceptions.SudokuWriteException;
import sudoku.dao.factories.SudokuBoardDaoFactory;
import sudoku.dao.interfaces.Dao;
import sudoku.dao.models.FileSudokuBoardDao;
import sudoku.model.exceptions.FillingBoardSudokuException;
import sudoku.model.models.SudokuBoard;
import sudoku.model.solver.BacktrackingSudokuSolver;

public class FileSudokuBoardDaoTest {
    // Directory path for testing
    private static final String TEST_DIRECTORY = "test_dir";

    private void cleanUpDirectory(File directory) {
        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isFile() && !file.getName().startsWith(".git")) {
                    file.delete();
                }
            }
        }
    }

    @AfterEach
    void tearDown() {
        cleanUpDirectory(new File(TEST_DIRECTORY));
    }

    @Test
    public void testWriteAndRead() {
        SudokuBoard sampleBoard = new SudokuBoard(new BacktrackingSudokuSolver());
        try {
            sampleBoard.solveGame();
        } catch (FillingBoardSudokuException e) {
            e.printStackTrace();
        }

        sampleBoard.setField(0, 0, 5);
        sampleBoard.setField(0, 5, 9);
        sampleBoard.setField(4, 7, 2);

        final String boardName = "test_board";

        assertNotNull(sampleBoard);

        try (Dao<SudokuBoard> dao = SudokuBoardDaoFactory.createSudokuBoardDao(TEST_DIRECTORY)) {
            assertDoesNotThrow(() -> dao.write(boardName, sampleBoard));

            assertTrue(new File(TEST_DIRECTORY, boardName).exists());

            SudokuBoard readBoard = assertDoesNotThrow(() -> dao.read(boardName));
            assertNotNull(readBoard);

            assertEquals(sampleBoard, readBoard);

            assertEquals(sampleBoard.getField(0, 0), readBoard.getField(0, 0));
            assertEquals(sampleBoard.getField(0, 5), readBoard.getField(0, 5));
            assertEquals(sampleBoard.getField(4, 7), readBoard.getField(4, 7));

        } catch (Exception e) {
            Assertions.fail();
        }

    }
        @Test
    void testRead_MissingFile_ThrowsSudokuReadException() {
        try (FileSudokuBoardDao dao = new FileSudokuBoardDao(TEST_DIRECTORY)) {
            assertThrows(SudokuReadException.class, () -> dao.read("does-not-exist"));
        }catch(Exception e){
            Assertions.fail();
        }
    }

    @Test
    void testWrite_MissingDirectory_ThrowsSudokuWriteException() {
        Path missingDirectory = Path.of(TEST_DIRECTORY).resolve("no-such-directory");
        
        SudokuBoard board = new SudokuBoard(new BacktrackingSudokuSolver());
        try (FileSudokuBoardDao dao = new FileSudokuBoardDao(missingDirectory.toString())) {
            assertThrows(SudokuWriteException.class, () -> dao.write("board", board));
        }catch(Exception e){
           Assertions.fail();
        }
    }

    @Test
    void testNames_ListsSavedBoards() {
        try (FileSudokuBoardDao dao = new FileSudokuBoardDao(TEST_DIRECTORY)) {
            dao.write("first", new SudokuBoard(new BacktrackingSudokuSolver()));
            dao.write("second", new SudokuBoard(new BacktrackingSudokuSolver()));

            List<String> names = dao.names();
            assertTrue(names.contains("first"));
            assertTrue(names.contains("second"));
        }catch(Exception e){
            Assertions.fail();
        }
    }

}
