package clientApplication;
import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

import java.io.File;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

import org.testng.Assert;
import org.testng.annotations.Test;

import clientApplicationPayloads.LoginPayload;
import clientApplicationPayloads.LoginResponse;
import clientApplicationPayloads.OrderResponse;
import clientApplicationPayloads.ProductResponse;

public class CompleteOrderFlow {
	static String token;
	static String userId;
	static String productId;
	static String orderId;
	static RequestSpecification req;
	
	
	@Test(priority = 1)
	public void loginUser() {
		req =new RequestSpecBuilder().setBaseUri("https://rahulshettyacademy.com").build();
		LoginPayload loginRequest = new LoginPayload();
		loginRequest.setUserEmail("praven@gmail.com");
		loginRequest.setUserPassword("Testing@1");
		
		LoginResponse loginResponse = given().spec(req)
			.contentType(ContentType.JSON)
			.accept("*/*")
			.body(loginRequest)
		.when()
			.post("api/ecom/auth/login")
		.then()
			.assertThat().statusCode(200)
			.extract().as(LoginResponse.class);
		Assert.assertEquals("Login Successfully", loginResponse.getMessage());
		token = loginResponse.getToken();
		userId = loginResponse.getUserId();
	}
	
	@Test(priority = 2)
	public void addProduct()
	{
		File image = new File(System.getProperty("user.dir")+"/download.jpg");
		ProductResponse pr = given().spec(req)
			.formParams("productName","qwerty")
			.formParams("productAddedBy",userId)
			.formParams("productCategory","fashion")
			.formParams("productSubCategory","shirts")
			.formParams("productPrice","11500")
			.formParams("productDescription","Addias Originals")
			.formParams("productFor","women")
			.multiPart("productImage",image)
			.headers("Authorization",token)
		.when()
			.post("api/ecom/product/add-product")
		.then()
			.assertThat().statusCode(201)
			.extract().as(ProductResponse.class);
			Assert.assertEquals("Product Added Successfully", pr.getMessage());
			productId= pr.getProductId();
	}
	
	@Test(priority = 3)
	public void creatOrder()
	{
		OrderResponse order = given().spec(req)
			.body("{\r\n"
					+ "  \"orders\": [\r\n"
					+ "    {\r\n"
					+ "      \"country\": \"India\",\r\n"
					+ "      \"productOrderedId\": \""+productId+"\"\r\n"
					+ "    }\r\n"
					+ "  ]\r\n"
					+ "}")
			.headers("Authorization",token)
			.contentType(ContentType.JSON)
		.when()
			.post("api/ecom/order/create-order")
		.then()
			.assertThat().statusCode(201)
			.extract().as(OrderResponse.class);
		Assert.assertEquals(order.getProductOrderId().get(0), productId);
		orderId = order.getOrders().get(0);
	}
	
	@Test(priority = 4)
	public void deleteOrder()
	{
		given().spec(req)
			.headers("Authorization", token)
			.pathParam("orderId",orderId)
		.when()
			.delete("api/ecom/order/delete-order/{orderId}")
		.then()
			.assertThat().statusCode(200)
			.body("message", equalTo("Orders Deleted Successfully"));
	}
	
	@Test(priority = 5)
	public void deleteProduct()
	{
		given().spec(req)
			.headers("Authorization", token)
			.pathParam("productId", productId)
		.when()
			.delete("api/ecom/product/delete-product/{productId}")
		.then()
			.assertThat().statusCode(200)
			.body("message", equalTo("Product Deleted Successfully"));
	}
	
}
