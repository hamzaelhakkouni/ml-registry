import connexion
import six

from swagger_server.models.entity_model_map_string_object import EntityModelMapStringObject  # noqa: E501
from swagger_server import util


def root_v1():  # noqa: E501
    """Point d&#x27;entrée de l&#x27;API (v1 / défaut)

    Retourne les liens hypermédias vers les ressources principales (users, models, evaluations, Swagger UI, OpenAPI). # noqa: E501


    :rtype: EntityModelMapStringObject
    """
    return 'do some magic!'


def root_v2_header(x_api_version):  # noqa: E501
    """Point d&#x27;entrée de l&#x27;API (v1 / défaut)

    Retourne les liens hypermédias vers les ressources principales (users, models, evaluations, Swagger UI, OpenAPI). # noqa: E501

    :param x_api_version: Version de l&#x27;API (2)
    :type x_api_version: str

    :rtype: EntityModelMapStringObject
    """
    return 'do some magic!'


def root_v2_uri():  # noqa: E501
    """Point d&#x27;entrée de l&#x27;API (v2 via URI)

     # noqa: E501


    :rtype: EntityModelMapStringObject
    """
    return 'do some magic!'
