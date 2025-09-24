package api.endpoints;

import static io.restassured.RestAssured.*;

import java.util.ResourceBundle;

import api.payload.User;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

public class UserEndPointsPropertiesFile {
	
	public static ResourceBundle getURL() {
		
		ResourceBundle routes = ResourceBundle.getBundle("routes");
		return routes;
		
	}

	public static Response createUser(User payload) {
		
		String post_url = getURL().getString("post_url");
	    Response response = given()
	        .accept(ContentType.JSON)
	        .contentType(ContentType.JSON)
	        .body(payload)
	        .log().all()   // log request
	    .when()
	        .post(Routes.post_url);

	    response.then().log().all(); // log response
	    return response;
	}
	public static Response readUser(String username) {
		String get_url = getURL().getString("get_url");
		
		Response response = 
				given()
				.pathParam("username", username)
			
		.when()
			.get(Routes.get_url);
		
		return response;
	}

	public static Response updateUser(String username,User payload) {
		String update_url = getURL().getString("update_url");
		
		Response response = given()
		        .accept(ContentType.JSON)
		        .contentType(ContentType.JSON)
		    	.pathParam("username", username)
		        .body(payload)
		        .log().all() 
			
		.when()
			.put(update_url);
		
		return response;
	}

	public static Response deleteUser(String username) {
		String delete_url = getURL().getString("delete_url");
		
		Response response = 
				given()
				.pathParam("username", username)
			
		.when()
			.delete(delete_url);
		
		return response;
	}

}
