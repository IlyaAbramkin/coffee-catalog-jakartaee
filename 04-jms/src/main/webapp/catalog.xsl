<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
    <xsl:output method="html" encoding="UTF-8"/>

    <xsl:variable name="stylesheet" select="/processing-instruction('xml-stylesheet')"/>
    <xsl:variable name="context" select="substring-before(substring-after($stylesheet, 'href=&quot;'), '/catalog.xsl')"/>
    <xsl:variable name="api" select="concat($context, '/api')"/>

    <xsl:template match="/">
        <html lang="ru">
            <head>
                <title>Каталог кофе</title>
                <link rel="stylesheet" href="{$context}/styles.css"/>
            </head>
            <body>
                <nav>
                    <a href="{$api}/coffee-sorts">Сорта кофе</a>
                    <a href="{$api}/roasters">Обжарщики</a>
                </nav>
                <main>
                    <xsl:apply-templates select="*"/>
                </main>
            </body>
        </html>
    </xsl:template>

    <xsl:template match="/roasters">
        <h1>Обжарщики</h1>
        <table>
            <thead>
                <tr>
                    <th>Название</th>
                    <th>Город</th>
                    <th>Страна</th>
                    <th>Год основания</th>
                </tr>
            </thead>
            <tbody>
                <xsl:for-each select="roaster">
                    <tr>
                        <td><a href="{$api}/roasters/{id}"><xsl:value-of select="name"/></a></td>
                        <td><xsl:value-of select="city"/></td>
                        <td><xsl:value-of select="country"/></td>
                        <td><xsl:value-of select="foundedYear"/></td>
                    </tr>
                </xsl:for-each>
            </tbody>
        </table>
        <xsl:if test="not(roaster)">
            <p>Обжарщиков пока нет.</p>
        </xsl:if>
    </xsl:template>

    <xsl:template match="/roaster">
        <h1><xsl:value-of select="name"/></h1>
        <p>Город: <xsl:value-of select="city"/></p>
        <p>Страна: <xsl:value-of select="country"/></p>
        <p>Год основания: <xsl:value-of select="foundedYear"/></p>
        <p><a href="{$api}/coffee-sorts?roasterId={id}">Сорта этого обжарщика</a></p>
    </xsl:template>

    <xsl:template match="/coffeeSorts">
        <h1>Сорта кофе</h1>
        <table>
            <thead>
                <tr>
                    <th>Название</th>
                    <th>Регион происхождения</th>
                    <th>Обжарка</th>
                    <th>Цена</th>
                    <th>Остаток, пачек</th>
                    <th>Обжарщик</th>
                </tr>
            </thead>
            <tbody>
                <xsl:for-each select="coffeeSort">
                    <tr>
                        <td><a href="{$api}/coffee-sorts/{id}"><xsl:value-of select="name"/></a></td>
                        <td><xsl:value-of select="originRegion"/></td>
                        <td><xsl:apply-templates select="roastLevel"/></td>
                        <td><xsl:value-of select="price"/></td>
                        <td><xsl:value-of select="stock"/></td>
                        <td><a href="{$api}/roasters/{roaster/id}"><xsl:value-of select="roaster/name"/></a></td>
                    </tr>
                </xsl:for-each>
            </tbody>
        </table>
        <xsl:if test="not(coffeeSort)">
            <p>Сортов кофе пока нет.</p>
        </xsl:if>
    </xsl:template>

    <xsl:template match="/coffeeSort">
        <h1><xsl:value-of select="name"/></h1>
        <p>Регион происхождения: <xsl:value-of select="originRegion"/></p>
        <p>Обжарка: <xsl:apply-templates select="roastLevel"/></p>
        <p>Цена: <xsl:value-of select="price"/></p>
        <p>Остаток, пачек: <xsl:value-of select="stock"/></p>
        <p>Обжарщик: <a href="{$api}/roasters/{roaster/id}"><xsl:value-of select="roaster/name"/></a></p>
    </xsl:template>

    <xsl:template match="/error">
        <h1>Ошибка</h1>
        <p class="error"><xsl:value-of select="message"/></p>
    </xsl:template>

    <xsl:template match="roastLevel">
        <xsl:choose>
            <xsl:when test=". = 'LIGHT'">Светлая</xsl:when>
            <xsl:when test=". = 'MEDIUM'">Средняя</xsl:when>
            <xsl:when test=". = 'DARK'">Тёмная</xsl:when>
            <xsl:otherwise><xsl:value-of select="."/></xsl:otherwise>
        </xsl:choose>
    </xsl:template>
</xsl:stylesheet>
