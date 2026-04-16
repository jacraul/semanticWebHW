package com.recipeapp.controller;

import com.recipeapp.service.ScraperService;
import com.recipeapp.service.XmlService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import java.io.File;
import java.io.StringWriter;

@RestController
@RequestMapping("/api")
public class UIController {

    @Autowired
    private XmlService xmlService;

    @Autowired
    private ScraperService scraperService;

    @PostMapping("/recipe/add")
    public String submitRecipe(@RequestParam String title, @RequestParam String cuisine1,
                               @RequestParam String cuisine2, @RequestParam String difficulty) {
        try {
            xmlService.addRecipe(title, cuisine1, cuisine2, difficulty);
            return "<script>alert('Recipe saved and validated!'); window.location.href='/';</script>";
        } catch (Exception e) {
            return "Failed to save (XSD Validation Error): " + e.getMessage();
        }
    }

    @PostMapping("/user/add")
    public String submitUser(@RequestParam String name, @RequestParam String surname,
                             @RequestParam String skill, @RequestParam String prefCuisine) {
        try {
            xmlService.addUser(name, surname, skill, prefCuisine);
            return "<script>alert('User saved!'); window.location.href='/';</script>";
        } catch (Exception e) {
            return "Failed to save User: " + e.getMessage();
        }
    }

    @GetMapping("/view")
    public String viewRecipesForUser(@RequestParam String userId) throws Exception {
        File xmlFile = new File("src/main/resources/xml/data.xml");
        File xslFile = new File("src/main/resources/xml/transform.xsl");

        TransformerFactory factory = TransformerFactory.newInstance();
        Transformer transformer = factory.newTransformer(new StreamSource(xslFile));

        String userSkill = xmlService.getUserSkillLevel(userId);
        if (userSkill == null || userSkill.isEmpty()) {
            return "User not found or has no skill level.";
        }

        transformer.setParameter("currentUserSkill", userSkill);
        StringWriter writer = new StringWriter();
        transformer.transform(new StreamSource(xmlFile), new StreamResult(writer));

        return writer.toString();
    }

    @GetMapping("/scrape")
    public String triggerScrape() {
        try {
            scraperService.scrapeAndGenerateXml();
            return "20 Recipes scraped and added to XML successfully!";
        } catch (Exception e) {
            return "Scraping failed: " + e.getMessage();
        }
    }
}