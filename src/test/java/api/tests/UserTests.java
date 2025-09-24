package api.tests;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.github.javafaker.Faker;

import api.endpoints.UserEndPoints;
import api.payload.User;
import io.restassured.response.Response;

public class UserTests {

    Faker faker;
    User userPayload;
    public Logger logger;

    @BeforeClass
    public void setupData() {
        faker = new Faker();
        userPayload = new User();
        userPayload.setId(faker.idNumber().hashCode());
        userPayload.setUsername(faker.name().username() + System.currentTimeMillis()); // unique username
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
        Response response = UserEndPoints.createUser(userPayload);
        response.then().log().all();
        Assert.assertEquals(response.getStatusCode(), 200);
        logger.info("**************************User Created***********************************");
    }

    @Test(priority = 2, dependsOnMethods = "testPostUser")
    public void testGetByUserName() throws InterruptedException {
        logger.info("*************************Reading User Info************************************");

        boolean found = false;
        Response response = null;

        // Retry up to 3 times if 404
        for (int i = 0; i < 3; i++) {
            response = UserEndPoints.readUser(this.userPayload.getUsername());
            if (response.getStatusCode() == 200) {
                found = true;
                break;
            }
            Thread.sleep(2000); // wait 2 sec before retry
        }

        response.then().log().all();
        Assert.assertTrue(found, "User should exist after creation");
        logger.info("*************************User Info Displayed************************************");
    }

    @Test(priority = 3, dependsOnMethods = "testGetByUserName")
    public void testUpdateByUserName() throws InterruptedException {
        logger.info("**************************Updating User details***********************************");

        // Update details except username
        userPayload.setFirstName(faker.name().firstName());
        userPayload.setLastName(faker.name().lastName());
        userPayload.setEmail(faker.internet().safeEmailAddress());

        Response response = UserEndPoints.updateUser(this.userPayload.getUsername(), userPayload);
        response.then().log().body();
        Assert.assertEquals(response.getStatusCode(), 200);

        // Verify update with retries
        boolean updated = false;
        Response responseAfterUpdate = null;
        for (int i = 0; i < 3; i++) {
            responseAfterUpdate = UserEndPoints.readUser(this.userPayload.getUsername());
            if (responseAfterUpdate.getStatusCode() == 200) {
                updated = true;
                break;
            }
            Thread.sleep(2000);
        }

        Assert.assertTrue(updated, "User should exist after update");
        logger.info("***************************User details Updated**********************************");
    }

    @Test(priority = 4, dependsOnMethods = "testUpdateByUserName")
    public void testDeleteUser() throws InterruptedException {
        logger.debug("*************************Deleting User***********************************");

        // Retry to ensure user exists before delete
        boolean exists = false;
        Response getResponse = null;
        for (int i = 0; i < 3; i++) {
            getResponse = UserEndPoints.readUser(this.userPayload.getUsername());
            if (getResponse.getStatusCode() == 200) {
                exists = true;
                break;
            }
            Thread.sleep(2000);
        }

        Assert.assertTrue(exists, "User should exist before delete");

        // Delete user
        Response deleteResponse = UserEndPoints.deleteUser(this.userPayload.getUsername());
        deleteResponse.then().log().all();
        Assert.assertEquals(deleteResponse.getStatusCode(), 200, "Delete response should be 200");

        // Verify deletion (user should not exist)
        boolean deleted = false;
        Response verifyDelete = null;
        for (int i = 0; i < 3; i++) {
            verifyDelete = UserEndPoints.readUser(this.userPayload.getUsername());
            if (verifyDelete.getStatusCode() == 404) {
                deleted = true;
                break;
            }
            Thread.sleep(2000);
        }

        Assert.assertTrue(deleted, "User should not exist after delete");
        logger.debug("*******************User Deleted ******************************************");
    }
}
