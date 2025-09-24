package api.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.github.javafaker.Faker;

import api.endpoints.UserEndPoints;
import api.payload.User;
import api.utilities.DataProviders;
import io.restassured.response.Response;

public class DDTests {
	

	User userPayload;

	//@Test(priority = 1, dataProvider = "Data", dataProviderClass = api.utilities.DataProviders.class)
	@Test(priority = 1, dataProvider = "Data", dataProviderClass=DataProviders.class)
	public void testPostUser(String userID,String userName, String firstName, String lastName, String email, String password, String phonenum) throws InterruptedException {
		
		userPayload = new  User();
		userPayload.setId(Integer.parseInt(userID));
		userPayload.setUsername(userName);
		userPayload.setEmail(email);
		userPayload.setPassword(password);
		userPayload.setFirstName(firstName);
		userPayload.setLastName(lastName);
		userPayload.setPhone(phonenum);
		
		Response response = UserEndPoints.createUser(userPayload);
		
		response.then().log().all();
		Assert.assertEquals(response.getStatusCode(), 200);
		Thread.sleep(5000);
	}
	//@Test(priority = 2, dataProvider = "UserNames", dataProviderClass = api.utilities.DataProviders.class)	
	@Test(priority = 2,dataProvider = "UserNames", dataProviderClass=DataProviders.class)
	public void testDeleteserName(String username) {
	    Response response = UserEndPoints.deleteUser(username);
	    response.then().log().all();
	    Assert.assertEquals(response.getStatusCode(), 200); // updated
	}
	

}
