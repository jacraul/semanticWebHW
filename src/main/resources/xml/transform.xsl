<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
    <xsl:param name="currentUserSkill"/>
    <xsl:template match="/">
        <html>
            <head>
                <title>Recipe Recommendations</title>
                <link rel="stylesheet" type="text/css" href="/style.css"/>
                <style>
                    .match { background-color: yellow; color: black; }
                    .no-match { background-color: green; color: white; }
                </style>
            </head>
            <body>
                <div class="container">
                    <h2>Recipe View</h2>
                    <table>
                        <tr>
                            <th>Title</th>
                            <th>Cuisines</th>
                            <th>Difficulty</th>
                        </tr>
                        <xsl:for-each select="RecipeSystem/Recipes/Recipe">
                            <xsl:choose>
                                <xsl:when test="Difficulty = $currentUserSkill">
                                    <tr class="match">
                                        <td><xsl:value-of select="Title"/></td>
                                        <td><xsl:value-of select="Cuisine1"/>, <xsl:value-of select="Cuisine2"/></td>
                                        <td><xsl:value-of select="Difficulty"/></td>
                                    </tr>
                                </xsl:when>
                                <xsl:otherwise>
                                    <tr class="no-match">
                                        <td><xsl:value-of select="Title"/></td>
                                        <td><xsl:value-of select="Cuisine1"/>, <xsl:value-of select="Cuisine2"/></td>
                                        <td><xsl:value-of select="Difficulty"/></td>
                                    </tr>
                                </xsl:otherwise>
                            </xsl:choose>
                        </xsl:for-each>
                    </table>
                    <a href="/" class="btn">Back to Home</a>
                </div>
            </body>
        </html>
    </xsl:template>
</xsl:stylesheet>