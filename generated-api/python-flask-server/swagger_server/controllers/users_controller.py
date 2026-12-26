import connexion
import six

from swagger_server.models.entity_model_map_string_string import EntityModelMapStringString  # noqa: E501
from swagger_server.models.entity_model_user import EntityModelUser  # noqa: E501
from swagger_server.models.entity_model_user_v2_dto import EntityModelUserV2DTO  # noqa: E501
from swagger_server.models.inline_response200 import InlineResponse200  # noqa: E501
from swagger_server.models.inline_response2002 import InlineResponse2002  # noqa: E501
from swagger_server.models.paged_model_entity_model_user import PagedModelEntityModelUser  # noqa: E501
from swagger_server.models.paged_model_entity_model_user_v2_dto import PagedModelEntityModelUserV2DTO  # noqa: E501
from swagger_server.models.user import User  # noqa: E501
from swagger_server import util


def create_user(body):  # noqa: E501
    """Créer un utilisateur

     # noqa: E501

    :param body: 
    :type body: dict | bytes

    :rtype: EntityModelUser
    """
    if connexion.request.is_json:
        body = User.from_dict(connexion.request.get_json())  # noqa: E501
    return 'do some magic!'


def create_user1(body):  # noqa: E501
    """Créer un utilisateur

     # noqa: E501

    :param body: 
    :type body: dict | bytes

    :rtype: EntityModelUser
    """
    if connexion.request.is_json:
        body = User.from_dict(connexion.request.get_json())  # noqa: E501
    return 'do some magic!'


def create_user2(body):  # noqa: E501
    """Créer un utilisateur

     # noqa: E501

    :param body: 
    :type body: dict | bytes

    :rtype: EntityModelUser
    """
    if connexion.request.is_json:
        body = User.from_dict(connexion.request.get_json())  # noqa: E501
    return 'do some magic!'


def delete_user(id):  # noqa: E501
    """Supprimer un utilisateur

     # noqa: E501

    :param id: 
    :type id: str

    :rtype: EntityModelMapStringString
    """
    return 'do some magic!'


def delete_user1(id):  # noqa: E501
    """Supprimer un utilisateur

     # noqa: E501

    :param id: 
    :type id: str

    :rtype: EntityModelMapStringString
    """
    return 'do some magic!'


def delete_user2(id):  # noqa: E501
    """Supprimer un utilisateur

     # noqa: E501

    :param id: 
    :type id: str

    :rtype: EntityModelMapStringString
    """
    return 'do some magic!'


def get_all_users(x_api_version, page=None, size=None, sort_by=None, direction=None, organization=None, city=None, country=None, search=None):  # noqa: E501
    """Lister les utilisateurs (v2 via en-tête X-API-Version: 2)

    Supporte pagination, tri, filtrage (organization, city, country) et recherche (firstName, lastName, email). Versionnement via /api/v1/users ou en-tête X-API-Version: 1. # noqa: E501

    :param x_api_version: 
    :type x_api_version: str
    :param page: Numéro de page (0-based)
    :type page: int
    :param size: Taille de la page (1-100)
    :type size: int
    :param sort_by: Champ de tri : registerDate, firstName, lastName, email, organization, dateOfBirth
    :type sort_by: str
    :param direction: Direction : asc ou desc
    :type direction: str
    :param organization: Filtre par organisation
    :type organization: str
    :param city: Filtre par ville
    :type city: str
    :param country: Filtre par pays
    :type country: str
    :param search: Recherche sur nom, prénom ou email
    :type search: str

    :rtype: InlineResponse2002
    """
    return 'do some magic!'


def get_all_users1(page=None, size=None, sort_by=None, direction=None, organization=None, city=None, country=None, search=None):  # noqa: E501
    """Lister les utilisateurs (v1 / défaut)

    Supporte pagination, tri, filtrage (organization, city, country) et recherche (firstName, lastName, email). Versionnement via /api/v1/users ou en-tête X-API-Version: 1. # noqa: E501

    :param page: Numéro de page (0-based)
    :type page: int
    :param size: Taille de la page (1-100)
    :type size: int
    :param sort_by: Champ de tri : registerDate, firstName, lastName, email, organization, dateOfBirth
    :type sort_by: str
    :param direction: Direction : asc ou desc
    :type direction: str
    :param organization: Filtre par organisation
    :type organization: str
    :param city: Filtre par ville
    :type city: str
    :param country: Filtre par pays
    :type country: str
    :param search: Recherche sur nom, prénom ou email
    :type search: str

    :rtype: PagedModelEntityModelUser
    """
    return 'do some magic!'


def get_all_users_v2_uri(page=None, size=None, sort_by=None, direction=None, organization=None, city=None, country=None, search=None):  # noqa: E501
    """Lister les utilisateurs (v2 via URI)

    Retourne un format enrichi v2 avec fullName, modelCount et evaluationCount. # noqa: E501

    :param page: 
    :type page: int
    :param size: 
    :type size: int
    :param sort_by: 
    :type sort_by: str
    :param direction: 
    :type direction: str
    :param organization: 
    :type organization: str
    :param city: 
    :type city: str
    :param country: 
    :type country: str
    :param search: 
    :type search: str

    :rtype: PagedModelEntityModelUserV2DTO
    """
    return 'do some magic!'


def get_user_by_id_v2_uri(id):  # noqa: E501
    """Récupérer un utilisateur par ID (v2 via URI)

     # noqa: E501

    :param id: 
    :type id: str

    :rtype: EntityModelUserV2DTO
    """
    return 'do some magic!'


def get_users_by_id(id, x_api_version):  # noqa: E501
    """Récupérer un utilisateur par ID (v2 via en-tête X-API-Version: 2)

     # noqa: E501

    :param id: 
    :type id: str
    :param x_api_version: 
    :type x_api_version: str

    :rtype: InlineResponse200
    """
    return 'do some magic!'


def get_users_by_id1(id):  # noqa: E501
    """Récupérer un utilisateur par ID (v1 / défaut)

     # noqa: E501

    :param id: 
    :type id: str

    :rtype: EntityModelUser
    """
    return 'do some magic!'


def update_user(body, id):  # noqa: E501
    """Mettre à jour un utilisateur

     # noqa: E501

    :param body: 
    :type body: dict | bytes
    :param id: 
    :type id: str

    :rtype: EntityModelUser
    """
    if connexion.request.is_json:
        body = User.from_dict(connexion.request.get_json())  # noqa: E501
    return 'do some magic!'


def update_user1(body, id):  # noqa: E501
    """Mettre à jour un utilisateur

     # noqa: E501

    :param body: 
    :type body: dict | bytes
    :param id: 
    :type id: str

    :rtype: EntityModelUser
    """
    if connexion.request.is_json:
        body = User.from_dict(connexion.request.get_json())  # noqa: E501
    return 'do some magic!'


def update_user2(body, id):  # noqa: E501
    """Mettre à jour un utilisateur

     # noqa: E501

    :param body: 
    :type body: dict | bytes
    :param id: 
    :type id: str

    :rtype: EntityModelUser
    """
    if connexion.request.is_json:
        body = User.from_dict(connexion.request.get_json())  # noqa: E501
    return 'do some magic!'
