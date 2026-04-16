package com.recipeapp.service;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class ScraperService {

    @Autowired
    private XmlService xmlService;

    private final String[] CUISINES = {"Italian", "Asian", "Mexican", "French", "Indian", "American"};
    private final String[] DIFFICULTIES = {"Beginner", "Intermediate", "Advanced"};

    public void scrapeAndGenerateXml() throws Exception {
        Document doc = Jsoup.connect("https://www.bbcgoodfood.com/recipes/collection/budget-autumn").get();
        Elements recipeCards = doc.select("h2.heading-4");

        Random random = new Random();

        for (int i = 0; i < 20 && i < recipeCards.size(); i++) {
            String title = recipeCards.get(i).text();
            String cuisine1 = CUISINES[random.nextInt(CUISINES.length)];
            String cuisine2 = CUISINES[random.nextInt(CUISINES.length)];
            String difficulty = DIFFICULTIES[random.nextInt(DIFFICULTIES.length)];

            xmlService.addRecipe(title, cuisine1, cuisine2, difficulty);
        }
    }
}