package controller;

import config.ItemModel;
import config.UserModel;
import io.restassured.RestAssured;
import io.restassured.response.Response;

import java.util.Properties;

import static io.restassured.RestAssured.given;

public class UserController {
    Properties prop;
    public UserController(Properties prop)
    {
        RestAssured.baseURI="https://dailyfinanceapi.roadtocareer.net";
        this.prop=prop;
    }

    public Response doRegister(UserModel userModel)
    {
        Response res=given().contentType("application/json")
                .body(userModel)
                .when().post("/api/auth/register");
        return res;

    }

    public Response doAdminLogin(UserModel userModel)
    {
        Response res=given().contentType("application/json")
                .body(userModel)
                .when().post("/api/auth/login");
        return res;
    }
 public Response getUserList()
 {
     Response res=given().contentType("application/json")
             .header("Authorization", "Bearer " + prop.getProperty("token"))
             .when().get("/api/user/users");

     return res;

 }
    public Response getInvUserList()
    {
        Response res=given().contentType("application/json")
                .when().get("/api/user/users");
        return res;

    }

    public Response searchUser(String userId)
    {
        Response res=given().contentType("application/json")
                .header("Authorization", "Bearer " + prop.getProperty("token"))
                .when().get("/api/user/"+userId);
        return res;
    }

    public Response updateUser(String userId,UserModel userModel)
    {
        Response res=given().contentType("application/json")
                .header("Authorization", "Bearer " + prop.getProperty("token"))
                .body(userModel)
                .when().put("/api/user/"+userId);
        return res;

    }

    public Response userLogin(UserModel userModel)
    {
        Response res=given().contentType("application/json")
                .body(userModel)
                .when().post("/api/auth/login");
        return res;

    }

    public Response itemList()
    {
        Response res=given().contentType("application/json")
                .header("Authorization", "Bearer " + prop.getProperty("userToken"))
                .when().get("/api/costs");
        return res;
    }

    public Response itemListInv()
    {
        Response res=given().contentType("application/json")
                .when().get("/api/costs");
        return res;
    }

    public Response addItem(ItemModel itemModel)
    {
        Response res=given().contentType("application/json")
                .header("Authorization", "Bearer " + prop.getProperty("userToken"))
                .body(itemModel)
                .when().post("/api/costs");
        return res;
    }

    public Response deleteItemInvalid(String itemId)
    {
        Response res=given().contentType("application/json")
                .when().delete("/api/costs/"+itemId);
        return res;
    }


    public Response deleteItem(String itemId)
    {
        Response res=given().contentType("application/json")
                .header("Authorization", "Bearer " + prop.getProperty("userToken"))
                .when().delete("/api/costs/"+itemId);
        return res;
    }

    public Response editItem(String itemId,ItemModel itemModel)
    {
        Response res=given().contentType("application/json")
                .header("Authorization", "Bearer " + prop.getProperty("userToken"))
                .body(itemModel)
                .when().put("/api/costs/"+itemId);
        return res;
    }





}
