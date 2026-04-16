package com.recipeapp.service;

import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import java.io.File;
import java.util.UUID;

@Service
public class XmlService {

    private final String XML_PATH = "src/main/resources/xml/data.xml";
    private final String XSD_PATH = "src/main/resources/xml/schema.xsd";

    private Document getXmlDocument() throws Exception {
        File xmlFile = new File(XML_PATH);
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        return builder.parse(xmlFile);
    }

    public void addRecipe(String title, String cuisine1, String cuisine2, String difficulty) throws Exception {
        Document doc = getXmlDocument();
        Element newRecipe = doc.createElement("Recipe");
        newRecipe.setAttribute("id", UUID.randomUUID().toString());

        Element titleNode = doc.createElement("Title");
        titleNode.setTextContent(title);
        Element c1Node = doc.createElement("Cuisine1");
        c1Node.setTextContent(cuisine1);
        Element c2Node = doc.createElement("Cuisine2");
        c2Node.setTextContent(cuisine2);
        Element diffNode = doc.createElement("Difficulty");
        diffNode.setTextContent(difficulty);

        newRecipe.appendChild(titleNode);
        newRecipe.appendChild(c1Node);
        newRecipe.appendChild(c2Node);
        newRecipe.appendChild(diffNode);

        doc.getElementsByTagName("Recipes").item(0).appendChild(newRecipe);
        validateAndSave(doc);
    }

    public void addUser(String name, String surname, String skill, String prefCuisine) throws Exception {
        Document doc = getXmlDocument();
        Element newUser = doc.createElement("User");
        int currentUsersCount = doc.getElementsByTagName("User").getLength();
        String newUserId = "user" + (currentUsersCount + 1);

        newUser.setAttribute("id", newUserId);

        Element nameNode = doc.createElement("Name");
        nameNode.setTextContent(name);
        Element surnameNode = doc.createElement("Surname");
        surnameNode.setTextContent(surname);
        Element skillNode = doc.createElement("SkillLevel");
        skillNode.setTextContent(skill);
        Element prefNode = doc.createElement("PreferredCuisine");
        prefNode.setTextContent(prefCuisine);

        newUser.appendChild(nameNode);
        newUser.appendChild(surnameNode);
        newUser.appendChild(skillNode);
        newUser.appendChild(prefNode);

        doc.getElementsByTagName("Users").item(0).appendChild(newUser);
        validateAndSave(doc);
    }

    private void validateAndSave(Document doc) throws Exception {
        SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        Schema schema = factory.newSchema(new File(XSD_PATH));
        Validator validator = schema.newValidator();
        validator.validate(new DOMSource(doc));

        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        Transformer transformer = transformerFactory.newTransformer();
        transformer.transform(new DOMSource(doc), new StreamResult(new File(XML_PATH)));
    }

    public NodeList getRecipesBySkill(String userId) throws Exception {
        Document doc = getXmlDocument();
        XPath xpath = XPathFactory.newInstance().newXPath();
        String expression = "//Recipe[Difficulty = /RecipeSystem/Users/User[@id='" + userId + "']/SkillLevel]";
        return (NodeList) xpath.compile(expression).evaluate(doc, XPathConstants.NODESET);
    }

    public NodeList getRecipesBySkillAndCuisine(String userId) throws Exception {
        Document doc = getXmlDocument();
        XPath xpath = XPathFactory.newInstance().newXPath();
        String expression = "//Recipe[Difficulty = /RecipeSystem/Users/User[@id='" + userId + "']/SkillLevel " +
                "and (Cuisine1 = /RecipeSystem/Users/User[@id='" + userId + "']/PreferredCuisine " +
                "or Cuisine2 = /RecipeSystem/Users/User[@id='" + userId + "']/PreferredCuisine)]";
        return (NodeList) xpath.compile(expression).evaluate(doc, XPathConstants.NODESET);
    }

    public NodeList getRecipesByCuisineInput(String targetCuisine) throws Exception {
        Document doc = getXmlDocument();
        XPath xpath = XPathFactory.newInstance().newXPath();
        String expression = "//Recipe[Cuisine1='" + targetCuisine + "' or Cuisine2='" + targetCuisine + "']";
        return (NodeList) xpath.compile(expression).evaluate(doc, XPathConstants.NODESET);
    }

    public String getUserSkillLevel(String userId) throws Exception {
        Document doc = getXmlDocument();
        XPath xpath = XPathFactory.newInstance().newXPath();
        String expression = "/RecipeSystem/Users/User[@id='" + userId + "']/SkillLevel";
        return (String) xpath.compile(expression).evaluate(doc, XPathConstants.STRING);
    }
}