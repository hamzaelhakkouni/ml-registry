# coding: utf-8

import sys
from setuptools import setup, find_packages

NAME = "swagger_server"
VERSION = "1.0.0"
# To install the library, run the following
#
# python setup.py install
#
# prerequisite: setuptools
# http://pypi.python.org/pypi/setuptools

REQUIRES = [
    "connexion",
    "swagger-ui-bundle>=0.0.2"
]

setup(
    name=NAME,
    version=VERSION,
    description="ML Registry REST API",
    author_email="",
    url="",
    keywords=["Swagger", "ML Registry REST API"],
    install_requires=REQUIRES,
    packages=find_packages(),
    package_data={'': ['swagger/swagger.yaml']},
    include_package_data=True,
    entry_points={
        'console_scripts': ['swagger_server=swagger_server.__main__:main']},
    long_description="""\
    API REST enrichie pour le registre de modèles Machine Learning (Master Data et IA - INPT).  Fonctionnalités avancées : - Pagination, tri, filtrage (framework, tag, owner, downloads, métrique...) et recherche - Versionnement de l&#x27;API via 2 techniques : URI (&#x60;/api/v1/...&#x60;, &#x60;/api/v2/...&#x60;) et en-tête HTTP (&#x60;X-API-Version: 1&#x60; ou &#x60;2&#x60;) - Négociation de contenu (&#x60;Accept&#x60; avec coefficients &#x60;q&#x60;) : &#x60;application/json&#x60;, &#x60;application/hal+json&#x60;, &#x60;application/xml&#x60;, &#x60;text/csv&#x60; - Politique CORS explicite (origines autorisées configurables) - Mise en cache HTTP (&#x60;Cache-Control&#x60;, &#x60;ETag&#x60;/&#x60;If-None-Match&#x60;, &#x60;Last-Modified&#x60;/&#x60;If-Modified-Since&#x60;, &#x60;Expires&#x60;, &#x60;Vary&#x60;) - Compression HTTP GET (&#x60;Accept-Encoding&#x60; avec coefficients &#x60;q&#x60;) : &#x60;gzip&#x60;, &#x60;deflate&#x60; - Internationalisation (&#x60;Accept-Language: fr|en&#x60; ou &#x60;?lang&#x3D;fr|en&#x60;) incluant le format des dates - Niveau 3 de Richardson (HATEOAS) avec liens &#x60;_links&#x60; 
    """
)
