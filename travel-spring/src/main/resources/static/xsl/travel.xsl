<?xml version="1.0" encoding="UTF-8"?>

<xsl:stylesheet version="1.0"
                xmlns:xsl="http://www.w3.org/1999/XSL/Transform">

    <xsl:output method="html" encoding="UTF-8"/>
    <xsl:param name="viewSuffix" select="''"/>
    <xsl:param name="contextPath" select="''"/>

    <xsl:variable name="objects"
                  select="/*[id and (username or name or title)]
        | /*/*[id and (username or name or title)]"/>

    <xsl:template match="/">
        <html lang="ru">
            <head>
                <meta charset="UTF-8"/>
                <title>Travel Memories — REST API</title>
                <link rel="stylesheet"
                      href="{$contextPath}/css/style.css"/>
            </head>

            <body>
                <header>
                    <h1>Travel Memories</h1>
                    <p>Просмотр данных REST API</p>
                </header>

                <main class="container">

                    <nav>
                        <a class="button"
                           href="{$contextPath}/api/users?format=xml{$viewSuffix}">
                            Пользователи
                        </a>

                        <a class="button"
                           href="{$contextPath}/api/trips?format=xml{$viewSuffix}">
                            Путешествия
                        </a>

                        <a class="button"
                           href="{$contextPath}/api/memories?format=xml{$viewSuffix}">
                            Воспоминания
                        </a>
                    </nav>

                    <xsl:choose>
                        <xsl:when test="$objects">
                            <div class="cards">
                                <xsl:apply-templates select="$objects"/>
                            </div>
                        </xsl:when>

                        <xsl:otherwise>
                            <p>Нет записей для отображения.</p>
                        </xsl:otherwise>
                    </xsl:choose>

                    <a class="back-link" href="{$contextPath}/">
                        На главную
                    </a>

                </main>
            </body>
        </html>
    </xsl:template>

    <!-- Пользователь -->
    <xsl:template match="*[id and username]">
        <div class="card">
            <h3>
                <a href="{$contextPath}/api/users/{id}?format=xml{$viewSuffix}">
                    <xsl:value-of select="username"/>
                </a>
            </h3>

            <p>ID: <xsl:value-of select="id"/></p>
            <p>Email: <xsl:value-of select="email"/></p>

            <a href="{$contextPath}/api/trips?format=xml{$viewSuffix}">
                Список путешествий
            </a>
        </div>
    </xsl:template>

    <!-- Путешествие -->
    <xsl:template match="*[id and name]">
        <div class="card">

            <h3>
                <a href="{$contextPath}/api/trips/{id}?format=xml{$viewSuffix}">
                    <xsl:value-of select="name"/>
                </a>
            </h3>

            <p>ID: <xsl:value-of select="id"/></p>
            <p>Страна: <xsl:value-of select="country"/></p>
            <p>Город: <xsl:value-of select="city"/></p>

            <xsl:if test="user/id">
                <p>
                    Пользователь:
                    <a href="{$contextPath}/api/users/{user/id}?format=xml{$viewSuffix}">
                        <xsl:value-of select="user/username"/>
                    </a>
                </p>
            </xsl:if>

            <a href="{$contextPath}/api/memories?format=xml{$viewSuffix}">
                Список воспоминаний
            </a>

        </div>
    </xsl:template>

    <!-- Воспоминание -->
    <xsl:template match="*[id and title]">
        <div class="card">

            <h3>
                <a href="{$contextPath}/api/memories/{id}?format=xml{$viewSuffix}">
                    <xsl:value-of select="title"/>
                </a>
            </h3>

            <p>ID: <xsl:value-of select="id"/></p>
            <p>Описание: <xsl:value-of select="description"/></p>
            <p>Широта: <xsl:value-of select="latitude"/></p>
            <p>Долгота: <xsl:value-of select="longitude"/></p>
            <p>Оценка: <xsl:value-of select="rating"/></p>
            <p>Хештеги: <xsl:value-of select="hashtags"/></p>

            <xsl:if test="trip/id">
                <p>
                    Путешествие:
                    <a href="{$contextPath}/api/trips/{trip/id}?format=xml{$viewSuffix}">
                        <xsl:value-of select="trip/name"/>
                    </a>
                </p>
            </xsl:if>

        </div>
    </xsl:template>

</xsl:stylesheet>