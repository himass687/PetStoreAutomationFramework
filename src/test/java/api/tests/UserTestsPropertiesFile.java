package api.tests;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.github.javafaker.Faker;

import api.endpoints.UserEndPoints;
import api.endpoints.UserEndPointsPropertiesFile;
import api.payload.User;
import io.restassured.response.Response;

public class UserTestsPropertiesFile {

    Faker faker;
    User userPayload;
    
    public Logger logger;

    @BeforeClass
    public void setupData() {
        faker = new Faker();
        userPayload = new User();
        userPayload.setId(faker.idNumber().hashCode());
        // Add timestamp to ensure username is unique
        userPayload.setUsername(faker.name().username() + System.currentTimeMillis());
        userPayload.setEmail(faker.internet().safeEmailAddress());
        userPayload.setPassword(faker.internet().password());
        userPayload.setFirstName(faker.name().firstName());
        userPayload.setLastName(faker.name().lastName());
        userPayload.setPhone(faker.phoneNumber().cellPhone());
        
        logger = LogManager.getLogger();
    }

    @Test(priority = 1)
    public void testPostUser() {
    	
    	logger.info("***********************Creating User**************************************");
        Response response = UserEndPointsPropertiesFile.createUser(userPayload);
        response.then().log().all();
        Assert.assertEquals(response.getStatusCode(), 200);
        
    	logger.info("**************************User Created***********************************");
    }

    @Test(priority = 2, dependsOnMethods = "testPostUser")
    public void testGetByUserName() {
    	logger.info("*************************Reading User Info************************************");
        Response response = UserEndPointsPropertiesFile.readUser(this.userPayload.getUsername());
        response.then().log().all();
        Assert.assertEquals(response.getStatusCode(), 200);
    	logger.info("*************************User Info Displayed************************************");
    }
    @Test(priority = 3, dependsOnMethods = "testGetByUserName")
    public void testUpdateByUserName() throws InterruptedException {
        logger.info("**************************Updating User details***********************************");

        // Update details except username
        userPayload.setFirstName(faker.name().firstName());
        userPayload.setLastName(faker.name().lastName());
        userPayload.setEmail(faker.internet().safeEmailAddress());

        Response response = UserEndPointsPropertiesFile.updateUser(this.userPayload.getUsername(), userPayload);
        response.then().log().body(); 
        Assert.assertEquals(response.getStatusCode(), 200);

        // Retry loop to verify update
        boolean updated = false;
        for (int i = 0; i < 3; i++) {
            Response responseAfterUpdate = UserEndPointsPropertiesFile.readUser(this.userPayload.getUsername());
            if (responseAfterUpdate.getStatusCode() == 200) {
                updated = true;
                break;
            }
            Thread.sleep(2000); // wait 2 sec before retry
        }

        Assert.assertTrue(updated, "User should exist after update");

        logger.info("***************************User details Updated**********************************");
    }

    @Test(priority = 4, dependsOnMethods = "testUpdateByUserName")
    public void testDeleteUser() {
    	
    	logger.debug("*************************Deleting User***********************************");
        // Verify user exists before deleting
        Response getResponse = UserEndPointsPropertiesFile.readUser(this.userPayload.getUsername());
        Assert.assertEquals(getResponse.getStatusCode(), 200, "User should exist before delete");

        // Delete user
        Response deleteResponse = UserEndPointsPropertiesFile.deleteUser(this.userPayload.getUsername());
        deleteResponse.then().log().all();
        Assert.assertEquals(deleteResponse.getStatusCode(), 200, "Delete response should be 200");

        // Verify user no longer exists
        Response verifyDelete = UserEndPointsPropertiesFile.readUser(this.userPayload.getUsername());
        Assert.assertEquals(verifyDelete.getStatusCode(), 404, "User should not exist after delete");
        
    	logger.debug("*******************User Deleted ******************************************");
    }

}
