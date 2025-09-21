package test;

import org.testng.annotations.Test;

import com.aventstack.extentreports.util.Assert;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import pojoclass.Contact;
import pojoclass.Loginrequest;
import pojoclass.post;
import pojoclass.update;
import io.restassured.http.ContentType;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

import java.util.HashMap;
import java.util.Map;

public class NewTest {
	
	public static String token;
	public static String contactId;
	public static String dynamicEmail;
  @Test(priority=1)
  public void f() {
	  RestAssured.baseURI = "https://thinking-tester-contact-list.herokuapp.com";

	  dynamicEmail = "test" + System.currentTimeMillis() + "@fake.com";
      post user = new post("Test", "User", dynamicEmail, "myPassword");

      Response response = given()
              .contentType(ContentType.JSON)
              .body(user)
      .when()
              .post("/users")
      .then()
              .statusCode(201)
              .body("token", notNullValue())
              .extract().response();

      token = response.jsonPath().getString("token");
      System.out.println("Token: " + token);
  }


  @Test(priority=2)
  public void getUserProfile() {
      RestAssured.baseURI = "https://thinking-tester-contact-list.herokuapp.com";
      Response getProfileResponse = given()
              .header("Authorization", "Bearer " + token)
      .when()
              .get("/users/me");
      getProfileResponse.then()
              .statusCode(200)
              .body("firstName", equalTo("Test"))
              .body("lastName", equalTo("User"));
      
      System.out.println("Response Code: " + getProfileResponse.getStatusCode());
      System.out.println("Response Body:\n" + getProfileResponse.getBody().prettyPrint());
  }
  
  @Test(priority=3)
  public void updateUserProfile() {
      RestAssured.baseURI = "https://thinking-tester-contact-list.herokuapp.com";
      update updatePayload = new update(
    	        "Updated", 
    	        "Username", 
    	        dynamicEmail, // Keep original email
    	        "ValidPass123!"); // Stronger password
    	    
    	    Response response = given()
    	        .contentType(ContentType.JSON)
    	        .header("Authorization", "Bearer " + token)
    	        .body(updatePayload)
    	    .when()
    	        .patch("/users/me")
    	    .then()
    	        .statusCode(200)
    	        .extract().response();
      System.out.println("Response: " + response.asPrettyString());
      
}
  
    @Test(priority=4)
  public void loginUser() {
 
      RestAssured.baseURI = "https://thinking-tester-contact-list.herokuapp.com";
      Loginrequest loginPayload = new Loginrequest(dynamicEmail, "ValidPass123!"); 
      
      Response response = given()
          .contentType(ContentType.JSON)
          .body(loginPayload)
      .when()
          .post("/users/login")
      .then()
          .statusCode(200)
          .body("token", notNullValue())
          .extract().response();

      token = response.jsonPath().getString("token");
      System.out.println("Login Token: " + token);

  
  }
  
      @Test(priority=5)
  public void addContact() {
      // Base URI
      RestAssured.baseURI = "https://thinking-tester-contact-list.herokuapp.com";

      Contact newContact = new Contact(
          "John", "Doe", "1970-01-01", "jdoe@fake.com", "8005555555",
          "1 Main St.", "Apartment A", "Anytown", "KS", "12345", "USA"
      );
      Response response = given()
          .contentType(ContentType.JSON)
          .header("Authorization", "Bearer " + token)
          .body(newContact)
      .when()
          .post("/contacts")
      .then()
          .statusCode(201)
          .body("firstName", equalTo("John"))
          .body("lastName", equalTo("Doe"))
          .extract().response();
      contactId = response.jsonPath().getString("_id");
      System.out.println("Extracted Contact ID: " + contactId);
      System.out.println("Contact created: " + response.asPrettyString());
  }
  
      @Test(priority=6)
  public void getContactList() {
    	  RestAssured.baseURI = "https://thinking-tester-contact-list.herokuapp.com";
    	    Response response = given()
    	            .contentType(ContentType.JSON)
    	            .header("Authorization", "Bearer " + token)
    	        .when()
    	            .get("/contacts")
    	        .then()
    	            .statusCode(200)
    	            .extract().response();

    	    System.out.println("Contact List:\n" + response.asPrettyString());
  }
  
       @Test(priority=7)
  public void updatecontact() {  
  RestAssured.baseURI = "https://thinking-tester-contact-list.herokuapp.com";
  System.out.println("Using Contact ID: " + contactId);
  System.out.println("Using Token: " + token);
  Contact updatedContact = new Contact(
      "Amy", "Miller", "1992-02-02",dynamicEmail, "8005554242",
      "13 School St.", "Apt. 5", "Washington", "QC", "A1A1A1", "Canada"
  );

  Response response = given()
      .contentType(ContentType.JSON)
      .header("Authorization", "Bearer " + token)
      .body(updatedContact)
  .when()
      .put("/contacts/" + contactId)
  .then()
      .statusCode(200)
      .extract().response();

  System.out.println("Updated Contact:\n" + response.asPrettyString());
}
  
  
        @Test(priority=8)
  public void updatecontacted() {
      // Base URI
      RestAssured.baseURI = "https://thinking-tester-contact-list.herokuapp.com";
  Contact updatedContact = new Contact(
      "Amy", "Miller", "1992-02-02", "amiller@fake.com", "8005554242",
      "13 School St.", "Apt. 5", "Washington", "QC", "A1A1A1", "Canada"
  );

  // Send PUT request
  Response response = given()
      .contentType(ContentType.JSON)
      .header("Authorization", "Bearer " + token)
      .body(updatedContact)
  .when()
      .put("/contacts/" + contactId)
  .then()
      .statusCode(200)
      .body("email", equalTo("amiller@fake.com"))
      .extract().response();

  System.out.println("Updated Contact:\n" + response.asPrettyString());
}
  
  @Test(priority=9)
  public void patchContactById() {

      RestAssured.baseURI = "https://thinking-tester-contact-list.herokuapp.com";
      Map<String, Object> patchPayload = new HashMap<>();
      patchPayload.put("firstName", "Anna");
      Response response = given()
          .contentType(ContentType.JSON)
          .header("Authorization", "Bearer " + token)
          .body(patchPayload)
      .when()
          .patch("/contacts/" + contactId)
      .then()
          .statusCode(200)
          .body("firstName", equalTo("Anna"))
          .extract().response();
      System.out.println("Patched Contact:\n" + response.asPrettyString());
  }
  @Test(priority=10)
  public void logoutUser() {
      // Base URI
      RestAssured.baseURI = "https://thinking-tester-contact-list.herokuapp.com";
      given()
          .contentType(ContentType.JSON)
          .header("Authorization", "Bearer " + token)
      .when()
          .post("/users/logout")
      .then()
          .statusCode(200);

      System.out.println("User successfully logged out.");
  }
}
  

