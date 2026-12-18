/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ServerFramework;
import java.io.Serializable;
/**
 *
 * @author olani
 */
public class Envelope implements Serializable {

/**
 * Envelope packages information sent between
 * the FTP client and server.
 *
 * Contains:
 * - Command
 * - Filename or argument
 * - File data or other information
 */
    private static final long serialVersionUID = 1L;

    // FTP command
    private String command;

    // Filename or first argument
    private String args1;

    // File bytes, filenames, or message data
    private Object args2;

    /**
     * Default constructor.
     */
    public Envelope() {
    }

    /**
     * Sets the FTP command.
     */
    public void setCommand(String command) {
        this.command = command;
    }

    /**
     * Returns the FTP command.
     */
    public String getCommand() {
        
        return command;
    }

    /**
     * Sets the filename or first argument.
     */
    public void setArgs1(String args1) {
        this.args1 = args1;
    }

    /**
     * Returns the filename or first argument.
     */
    public String getArgs1() {
        return args1;
    }

    /**
     * Sets the file data or additional information.
     */
    public void setArgs2(Object args2) {
        this.args2 = args2;
    }

    /**
     * Returns the file data or additional information.
     */
    public Object getArgs2() {
        return args2;
    }
}
