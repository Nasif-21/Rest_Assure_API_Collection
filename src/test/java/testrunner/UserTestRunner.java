package testrunner;


import com.github.javafaker.Faker;
import config.ItemModel;
import config.Setup;
import config.UserModel;
import controller.UserController;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.apache.commons.configuration.ConfigurationException;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import utils.Utils;


public class UserTestRunner extends Setup {
    UserController userController;
    @BeforeClass
    public void myUserController()
    {
        userController=new UserController(prop);
    }

    @Test(priority = 1,description = "Doing a login")
    public void doRegister() throws ConfigurationException {
        UserModel userModel=new UserModel();
        Faker faker=new Faker();
        userModel.setFirstName(faker.name().firstName());
        userModel.setLastName(faker.name().lastName());
        userModel.setEmail("skfamily0304+"+ Utils.generateRandomNumber(10,99)+"@gmail.com");
        userModel.setPassword("1234");
        userModel.setPhoneNumber("013"+Utils.generateRandomNumber(10000000,99999999));
        userModel.setAddress(faker.country().capital());
        userModel.setGender("Male");
        userModel.setTermsAccepted(true);
        Response res=userController.doRegister(userModel);
        System.out.println(res.asString());

        JsonPath jsonObj=res.jsonPath();
        String userId=jsonObj.get("_id");
        String firstName=jsonObj.get("firstName");
        String lastName=jsonObj.get("lastName");
        String email=jsonObj.get("email");
        String role=jsonObj.get("role");

        Utils.setEnv("userId",userId);
        Utils.setEnv("firstName",firstName);
        Utils.setEnv("lastName",lastName);
        Utils.setEnv("email",email);
        Utils.setEnv("role",role);


    }
    @Test(priority = 2,description = "No register if mandatory field is missing")
    public void doRegisterExceptMandatory()
    {
        UserModel userModel=new UserModel();
        Faker faker=new Faker();
        userModel.setFirstName(faker.name().firstName());
        userModel.setLastName(faker.name().lastName());
        userModel.setPassword("1234");
        userModel.setPhoneNumber("013"+Utils.generateRandomNumber(10000000,99999999));
        userModel.setAddress(faker.country().capital());
        userModel.setGender("Male");
        userModel.setTermsAccepted(true);
        Response res=userController.doRegister(userModel);
        System.out.println(res.asString());
        Assert.assertTrue(res.asString().contains("Server error"),"Mandatory fields missing is not allowed");

    }

    @Test(priority = 3,description = "Do invalid admin login")
    public void invalidadminLogin()
    {
        UserModel userModel=new UserModel();
        userModel.setEmail("newAdmin@test.com");
        userModel.setPassword("1224");
        Response res=userController.doAdminLogin(userModel);
        System.out.println(res.asString());
        Assert.assertTrue(res.asString().contains("Invalid email or password"),"Invalid admin access denied");

    }

    @Test(priority = 4,description = "Valid admin login")
    public void adminLogin() throws ConfigurationException {
        UserModel userModel=new UserModel();
        userModel.setEmail("admin@test.com");
        userModel.setPassword("admin123");
        Response res=userController.doAdminLogin(userModel);
        System.out.println(res.asString());


        JsonPath jsonObj=res.jsonPath();
        String adminLogToken=jsonObj.get("token");
        String adminId=jsonObj.get("_id");

        Utils.setEnv("token",adminLogToken);
        Utils.setEnv("admin_id",adminId);

    }
    @Test(priority = 5,description = "Get user list without token")
    public void invalidUserList()
    {
        Response res=userController.getInvUserList();
        System.out.println(res.asString());
        Assert.assertTrue(res.asString().contains("Not authorized, no token"),"No userlist is shown when token is unavailable");

    }

    @Test(priority = 6,description = "Get user list")
    public void getUserList()
    {
        Response res= userController.getUserList();
        System.out.println(res.getStatusCode());
        Assert.assertEquals(res.getStatusCode(),200,"Userlist assertion successful");


    }
@Test(priority = 7,description = "Search an invalid user")
    public void getInvalidUser()
{
    Response res=userController.searchUser("156667");
    System.out.println(res.asString());
    Assert.assertTrue(res.asString().contains("User not found"),"Invalid user is not found");
}

@Test(priority = 8,description = "Search an valid user and verify details")
    public void getUser()
{
    String userId=prop.getProperty("userId");
    Response res=userController.searchUser(userId);
    System.out.println(res.asString());

    JsonPath jsonObj=res.jsonPath();
    String idActual= jsonObj.get("_id");;

    Assert.assertEquals(idActual,userId,"User Id matched");

}
@Test(priority = 9,description = "Update an user information")
    public void updateUser()
{
    String userId=prop.getProperty("userId");
    //System.out.println(userId);
    UserModel userModel=new UserModel();
    userModel.setFirstName("Update user"+Utils.generateRandomNumber(10,99));
    userModel.setLastName(prop.getProperty("lastName"));
    userModel.setEmail(prop.getProperty("email"));
    userModel.setPassword("1234");
    userModel.setPhoneNumber("013"+Utils.generateRandomNumber(10000000,99999999));
    userModel.setAddress("London");
    userModel.setGender("Male");
    userModel.setTermsAccepted(true);
    Response res=userController.updateUser(userId,userModel);
    System.out.println(res.asString());


}
@Test(priority = 10,description = "Login with invalid user")
    public void invalidUserLogin()
{
    UserModel userModel=new UserModel();
    userModel.setEmail("nonExistedUser@gmail.com");
    userModel.setPassword("1234");
    Response res=userController.userLogin(userModel);
    System.out.println(res.asString());
    Assert.assertTrue(res.asString().contains("Invalid email or password"),"Invalid users are not allowed");

}

@Test(priority = 11,description = "Login with proper user")
    public void validUserLogin() throws ConfigurationException {
    UserModel userModel=new UserModel();
    userModel.setEmail("skfamily0304+91@gmail.com");
    userModel.setPassword("1234");
    Response res=userController.userLogin(userModel);
    System.out.println(res.asString());

    JsonPath jsonObj=res.jsonPath();
    String userToken=jsonObj.get("token");
    String userEmail=jsonObj.get("email");
    String userCostId=jsonObj.get("_id");

    Utils.setEnv("userToken",userToken);
    Utils.setEnv("userEmail",userEmail);
    Utils.setEnv("userCostId",userCostId);


}
 @Test(priority = 12,description = "Get item lists from user without token")
    public void getInvalidItemList()
    {
        Response res=userController.itemListInv();
        System.out.println(res.asString());
        Assert.assertTrue(res.asString().contains("Not authorized, no token"),"Invalid Token is not allowed ");
    }


@Test(priority = 13,description = "Get item lists from user")
    public void getItemList() throws ConfigurationException {
    Response res=userController.itemList();
    System.out.println(res.asString());

    JsonPath jsonObj=res.jsonPath();
    String item1Id=jsonObj.get("[0]._id");
    String item1Name=jsonObj.get("[0].itemName");
    String item2Id=jsonObj.get("[1]._id");
    String item2Name=jsonObj.get("[1].itemName");
    String item3Id=jsonObj.get("[2]._id");
    String item3Name=jsonObj.get("[2].itemName");
    int item3Quantity=jsonObj.get("[3].quantity");
    int item3Amount=jsonObj.get("[3].amount");
    String item3PurchaseDate=jsonObj.get("[3].purchaseDate");
    String item3Remarks=jsonObj.get("[3].remarks");
    String item3Month=jsonObj.get("[3].month");

    Utils.setEnv("item_1_id",item1Id);
    Utils.setEnv("item_1_name",item1Name);
    Utils.setEnv("item_2_id",item2Id);
    Utils.setEnv("item_2_name",item2Name);
    Utils.setEnv("item_3_id",item3Id);
    Utils.setEnv("item_3_name",item3Name);
    Utils.setEnv("item_3_quantity",String.valueOf(item3Quantity));
    Utils.setEnv("item_3_Amount",String.valueOf(item3Amount));
    Utils.setEnv("item_3_PurchaseDate",item3PurchaseDate);
    Utils.setEnv("item_3_remarks",item3Remarks);
    Utils.setEnv("item_3_month",item3Month);

}
@Test(priority = 14, description = "Add an item in list")
    public void addItem() throws ConfigurationException {
    ItemModel itemModel=new ItemModel();
    Faker faker=new Faker();
    itemModel.setItemName(faker.commerce().productName());
    itemModel.setAmount("0"+Utils.generateRandomNumber(5,10));
    itemModel.setMonth("November");
    itemModel.setPurchaseDate("2025-11-03");
    itemModel.setQuantity("0"+Utils.generateRandomNumber(2,6));
    itemModel.setRemarks("API called");

    Response res=userController.addItem(itemModel);
    System.out.println(res.asString());
    JsonPath jsonObj=res.jsonPath();
    String item4Id=jsonObj.get("_id");
    String item4Name=jsonObj.get("itemName");

    Utils.setEnv("item_4_id",item4Id);
    Utils.setEnv("item_4_name",item4Name);


}


@Test(priority = 15,description = "Edit valid item")
public void editValid()
{
    ItemModel itemModel=new ItemModel();
    Faker faker=new Faker();
    String itemId=prop.getProperty("item_3_id");
    itemModel.setItemName(faker.commerce().productName());
    itemModel.setAmount(prop.getProperty("item_3_Amount"));
    itemModel.setMonth(prop.getProperty("item_3_month"));
    itemModel.setPurchaseDate(prop.getProperty("item_3_PurchaseDate"));
    itemModel.setQuantity(prop.getProperty("item_3_quantity"));
    itemModel.setRemarks(prop.getProperty("item_3_remarks"));


    Response res=userController.editItem(itemId,itemModel);
    System.out.println(res.asString());
    Assert.assertEquals(res.getStatusCode(),200,"Item updated properly");





}

@Test(priority = 16,description ="Delete item with no authorization")
    public void invalidDelete()
{
    String itemId=prop.getProperty("item_4_id");
    Response res=userController.deleteItemInvalid(itemId);
    System.out.println(res.asString());
    Assert.assertTrue(res.asString().contains("Not authorized, no token"),"No delete without authorization");

}

@Test(priority = 17,description = "Delete item")
    public void deleteItem()
{
    String itemId=prop.getProperty("item_4_id");
    Response res=userController.deleteItem(itemId);
    System.out.println(res.asString());
}





}
