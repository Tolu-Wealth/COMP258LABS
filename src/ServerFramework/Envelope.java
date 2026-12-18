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
 * Envelope is used to package information sent
 * between the FTP client and server.
 *
 * It contains a command, an argument and additional data.
 */
    private static final long serialVersionUID = 1L;

    private String command;
    private String args1;
    private Object args2;

    /**
     * Constructor.
     */
    public Envelope() {
    }

    /**
     * Sets the command.
     */
    public void setCommand(String command) {
        this.command = command;
    }

    /**
     * Gets the command.
     */
    public String getCommand() {
        return command;
    }

    /**
     * Sets the first argument, usually the filename.
     */
    public void setArgs1(String args1) {
        this.args1 = args1;
    }

    /**
     * Gets the first argument.
     */
    public String getArgs1() {
        return args1;
    }

    /**
     * Sets the second argument or data.
     */
    public void setArgs2(Object args2) {
        this.args2 = args2;
    }

    /**
     * Gets the second argument or data.
     */
    public Object getArgs2() {
        return args2;
    }
}
  

