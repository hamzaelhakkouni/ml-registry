
package com.inpt.mlregistry.config;

import com.inpt.mlregistry.dao.UserDAO;
import com.inpt.mlregistry.dao.ModelDAO;
import com.inpt.mlregistry.dao.EvaluationDAO;

import com.inpt.mlregistry.model.User;
import com.inpt.mlregistry.model.Model;
import com.inpt.mlregistry.model.Evaluation;
import com.inpt.mlregistry.model.Location;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class DataLoader implements CommandLineRunner {

    private final UserDAO userDao;
    private final ModelDAO modelDao;
    private final EvaluationDAO evaluationDao;

    public DataLoader(
            UserDAO userDao,
            ModelDAO modelDao,
            EvaluationDAO evaluationDao) {
        this.userDao = userDao;
        this.modelDao = modelDao;
        this.evaluationDao = evaluationDao;
    }

    @Override
    public void run(String... args) {

        if (userDao.count() > 0 || modelDao.count() > 0 || evaluationDao.count() > 0) {
            return;
        }

        User ahmed = new User();
        ahmed.setTitle("Mr");
        ahmed.setFirstName("Ahmed");
        ahmed.setLastName("Alami");
        ahmed.setEmail("ahmed.alami@example.com");
        ahmed.setOrganization("INPT");
        ahmed.setDateOfBirth(LocalDate.of(2000, 5, 15));
        ahmed.setPhone("+212600000001");
        ahmed.setPicture("https://example.com/ahmed.jpg");

        Location location1 = new Location();
        location1.setStreet("Avenue Allal Al Fassi");
        location1.setCity("Rabat");
        location1.setState("Rabat-Sale-Kenitra");
        location1.setCountry("Morocco");
        location1.setTimezone("Africa/Casablanca");
        ahmed.setLocation(location1);

        User sara = new User();
        sara.setTitle("Ms");
        sara.setFirstName("Sara");
        sara.setLastName("Bennani");
        sara.setEmail("sara.bennani@example.com");
        sara.setOrganization("INPT");
        sara.setDateOfBirth(LocalDate.of(2001, 8, 20));
        sara.setPhone("+212600000002");
        sara.setPicture("https://example.com/sara.jpg");

        Location location2 = new Location();
        location2.setStreet("Avenue Mohammed V");
        location2.setCity("Casablanca");
        location2.setState("Casablanca-Settat");
        location2.setCountry("Morocco");
        location2.setTimezone("Africa/Casablanca");
        sara.setLocation(location2);

        User youssef = new User();
        youssef.setTitle("Mr");
        youssef.setFirstName("Youssef");
        youssef.setLastName("Idrissi");
        youssef.setEmail("youssef.idrissi@example.com");
        youssef.setOrganization("INPT");
        youssef.setDateOfBirth(LocalDate.of(1999, 12, 10));
        youssef.setPhone("+212600000003");
        youssef.setPicture("https://example.com/youssef.jpg");

        Location location3 = new Location();
        location3.setStreet("Avenue Hassan II");
        location3.setCity("Marrakech");
        location3.setState("Marrakech-Safi");
        location3.setCountry("Morocco");
        location3.setTimezone("Africa/Casablanca");
        youssef.setLocation(location3);

        userDao.saveAll(List.of(ahmed, sara, youssef));

        Model model1 = new Model();
        model1.setName("Image Classification CNN");
        model1.setDescription("A convolutional neural network for image classification.");
        model1.setFramework("pytorch");
        model1.setVersion("1.0.0");
        model1.setArtifactUrl("https://example.com/models/cnn");
        model1.setTags(List.of("computer-vision", "deep-learning", "classification"));
        model1.setOwner(ahmed);

        Model model2 = new Model();
        model2.setName("Object Detection YOLO");
        model2.setDescription("An object detection model based on YOLO architecture.");
        model2.setFramework("pytorch");
        model2.setVersion("2.1.0");
        model2.setArtifactUrl("https://example.com/models/yolo");
        model2.setTags(List.of("computer-vision", "object-detection"));
        model2.setOwner(ahmed);

        Model model3 = new Model();
        model3.setName("House Price Prediction");
        model3.setDescription("A machine learning model for predicting house prices.");
        model3.setFramework("sklearn");
        model3.setVersion("1.2.0");
        model3.setArtifactUrl("https://example.com/models/house-price");
        model3.setTags(List.of("regression", "prediction", "machine-learning"));
        model3.setOwner(sara);

        Model model4 = new Model();
        model4.setName("Sentiment Analysis NLP");
        model4.setDescription("A natural language processing model for sentiment analysis.");
        model4.setFramework("tensorflow");
        model4.setVersion("1.0.0");
        model4.setArtifactUrl("https://example.com/models/sentiment");
        model4.setTags(List.of("nlp", "sentiment-analysis"));
        model4.setOwner(sara);

        Model model5 = new Model();
        model5.setName("Diabetes Prediction");
        model5.setDescription("A classification model for diabetes risk prediction.");
        model5.setFramework("xgboost");
        model5.setVersion("1.1.0");
        model5.setArtifactUrl("https://example.com/models/diabetes");
        model5.setTags(List.of("healthcare", "classification"));
        model5.setOwner(youssef);

        modelDao.saveAll(List.of(model1, model2, model3, model4, model5));

        Evaluation evaluation1 = new Evaluation();
        evaluation1.setMetric("accuracy");
        evaluation1.setValue(0.95f);
        evaluation1.setDatasetName("ImageNet");
        evaluation1.setComment("Excellent classification performance.");
        evaluation1.setAuthor(ahmed);
        evaluation1.setModel(model1);

        Evaluation evaluation2 = new Evaluation();
        evaluation2.setMetric("f1");
        evaluation2.setValue(0.92f);
        evaluation2.setDatasetName("ImageNet");
        evaluation2.setComment("Good balance between precision and recall.");
        evaluation2.setAuthor(sara);
        evaluation2.setModel(model1);

        Evaluation evaluation3 = new Evaluation();
        evaluation3.setMetric("auc");
        evaluation3.setValue(0.97f);
        evaluation3.setDatasetName("COCO");
        evaluation3.setComment("Very good detection performance.");
        evaluation3.setAuthor(ahmed);
        evaluation3.setModel(model2);

        Evaluation evaluation4 = new Evaluation();
        evaluation4.setMetric("accuracy");
        evaluation4.setValue(0.91f);
        evaluation4.setDatasetName("COCO");
        evaluation4.setComment("Reliable object detection results.");
        evaluation4.setAuthor(youssef);
        evaluation4.setModel(model2);

        Evaluation evaluation5 = new Evaluation();
        evaluation5.setMetric("rmse");
        evaluation5.setValue(2.45f);
        evaluation5.setDatasetName("Housing Dataset");
        evaluation5.setComment("Acceptable prediction error.");
        evaluation5.setAuthor(sara);
        evaluation5.setModel(model3);

        Evaluation evaluation6 = new Evaluation();
        evaluation6.setMetric("mae");
        evaluation6.setValue(1.85f);
        evaluation6.setDatasetName("Housing Dataset");
        evaluation6.setComment("Good average prediction error.");
        evaluation6.setAuthor(ahmed);
        evaluation6.setModel(model3);

        Evaluation evaluation7 = new Evaluation();
        evaluation7.setMetric("accuracy");
        evaluation7.setValue(0.89f);
        evaluation7.setDatasetName("IMDb Reviews");
        evaluation7.setComment("Good sentiment classification.");
        evaluation7.setAuthor(youssef);
        evaluation7.setModel(model4);

        Evaluation evaluation8 = new Evaluation();
        evaluation8.setMetric("f1");
        evaluation8.setValue(0.93f);
        evaluation8.setDatasetName("IMDb Reviews");
        evaluation8.setComment("Strong classification performance.");
        evaluation8.setAuthor(sara);
        evaluation8.setModel(model4);

        Evaluation evaluation9 = new Evaluation();
        evaluation9.setMetric("auc");
        evaluation9.setValue(0.90f);
        evaluation9.setDatasetName("Diabetes Dataset");
        evaluation9.setComment("Good discrimination performance.");
        evaluation9.setAuthor(ahmed);
        evaluation9.setModel(model5);

        Evaluation evaluation10 = new Evaluation();
        evaluation10.setMetric("accuracy");
        evaluation10.setValue(0.94f);
        evaluation10.setDatasetName("Diabetes Dataset");
        evaluation10.setComment("High classification accuracy.");
        evaluation10.setAuthor(youssef);
        evaluation10.setModel(model5);

        evaluationDao.saveAll(List.of(
                evaluation1, evaluation2, evaluation3, evaluation4, evaluation5,
                evaluation6, evaluation7, evaluation8, evaluation9, evaluation10
        ));

        System.out.println("===== TEST DATA INSERTED SUCCESSFULLY =====");
        System.out.println("Users: " + userDao.count());
        System.out.println("Models: " + modelDao.count());
        System.out.println("Evaluations: " + evaluationDao.count());
    }
}
