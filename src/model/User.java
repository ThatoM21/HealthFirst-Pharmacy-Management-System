package model;
import db.DatabaseConnection;
public class User {

    // these private variables will be accessed through methods
    // OOP concept: encapsulation
    private int userId;
    private String username;
    private String password;
    private String role;
    private String fullName;

    public User(int userId, String username, String password, String role, String fullName){

        this.userId = userId;
        this.username = username;
        this.password = password;
        this.role = role;
        this.fullName = fullName;
    }

    public int getUserId(){
        return userId;
    }

    public String getUsername(){
        return username;
    }

    public String getPassword(){
        return password;
    }

    public String getRole(){
        return role;
    }

    public String getFullName(){
        return fullName;
    }

    public void setUsername(String username){
        this.username = username;
    }

    public void setPassword(String password){
        this.password = password;
    }

    public void setRole(String role){
        this.role = role;
    }

    public void setFullName(String fullName){
        this.fullName = fullName;
    }

}
