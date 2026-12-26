import connexion
import six

from swagger_server.models.entity_model_evaluation import EntityModelEvaluation  # noqa: E501
from swagger_server.models.entity_model_evaluation_v2_dto import EntityModelEvaluationV2DTO  # noqa: E501
from swagger_server.models.entity_model_map_string_string import EntityModelMapStringString  # noqa: E501
from swagger_server.models.evaluation_create_dto import EvaluationCreateDTO  # noqa: E501
from swagger_server.models.inline_response2004 import InlineResponse2004  # noqa: E501
from swagger_server.models.inline_response2005 import InlineResponse2005  # noqa: E501
from swagger_server.models.paged_model_entity_model_evaluation import PagedModelEntityModelEvaluation  # noqa: E501
from swagger_server.models.paged_model_entity_model_evaluation_v2_dto import PagedModelEntityModelEvaluationV2DTO  # noqa: E501
from swagger_server import util


def create_evaluation(body):  # noqa: E501
    """Créer une évaluation

     # noqa: E501

    :param body: 
    :type body: dict | bytes

    :rtype: EntityModelEvaluation
    """
    if connexion.request.is_json:
        body = EvaluationCreateDTO.from_dict(connexion.request.get_json())  # noqa: E501
    return 'do some magic!'


def create_evaluation1(body):  # noqa: E501
    """Créer une évaluation

     # noqa: E501

    :param body: 
    :type body: dict | bytes

    :rtype: EntityModelEvaluation
    """
    if connexion.request.is_json:
        body = EvaluationCreateDTO.from_dict(connexion.request.get_json())  # noqa: E501
    return 'do some magic!'


def create_evaluation2(body):  # noqa: E501
    """Créer une évaluation

     # noqa: E501

    :param body: 
    :type body: dict | bytes

    :rtype: EntityModelEvaluation
    """
    if connexion.request.is_json:
        body = EvaluationCreateDTO.from_dict(connexion.request.get_json())  # noqa: E501
    return 'do some magic!'


def delete_evaluation(id):  # noqa: E501
    """Supprimer une évaluation

     # noqa: E501

    :param id: 
    :type id: str

    :rtype: EntityModelMapStringString
    """
    return 'do some magic!'


def delete_evaluation1(id):  # noqa: E501
    """Supprimer une évaluation

     # noqa: E501

    :param id: 
    :type id: str

    :rtype: EntityModelMapStringString
    """
    return 'do some magic!'


def delete_evaluation2(id):  # noqa: E501
    """Supprimer une évaluation

     # noqa: E501

    :param id: 
    :type id: str

    :rtype: EntityModelMapStringString
    """
    return 'do some magic!'


def get_all_evaluation(x_api_version, page=None, size=None, sort_by=None, direction=None, metric=None, dataset_name=None, min_value=None, max_value=None, model_id=None, author_id=None, search=None):  # noqa: E501
    """Lister les évaluations (v2 via en-tête X-API-Version: 2)

    Supporte pagination, tri, filtrage (metric, datasetName, minValue, maxValue, modelId, authorId) et recherche (comment, datasetName, metric). # noqa: E501

    :param x_api_version: 
    :type x_api_version: str
    :param page: Numéro de page (0-based)
    :type page: int
    :param size: Taille de la page (1-100)
    :type size: int
    :param sort_by: Champ de tri : publishDate, metric, value, datasetName
    :type sort_by: str
    :param direction: Direction : asc ou desc
    :type direction: str
    :param metric: Filtre par métrique (ex: accuracy, f1, auc, rmse, mae)
    :type metric: str
    :param dataset_name: Filtre par dataset
    :type dataset_name: str
    :param min_value: Valeur minimale
    :type min_value: float
    :param max_value: Valeur maximale
    :type max_value: float
    :param model_id: Filtre par ID modèle
    :type model_id: str
    :param author_id: Filtre par ID auteur
    :type author_id: str
    :param search: Recherche sur commentaire, dataset ou métrique
    :type search: str

    :rtype: InlineResponse2004
    """
    return 'do some magic!'


def get_all_evaluation1(page=None, size=None, sort_by=None, direction=None, metric=None, dataset_name=None, min_value=None, max_value=None, model_id=None, author_id=None, search=None):  # noqa: E501
    """Lister les évaluations (v1 / défaut)

    Supporte pagination, tri, filtrage (metric, datasetName, minValue, maxValue, modelId, authorId) et recherche (comment, datasetName, metric). # noqa: E501

    :param page: Numéro de page (0-based)
    :type page: int
    :param size: Taille de la page (1-100)
    :type size: int
    :param sort_by: Champ de tri : publishDate, metric, value, datasetName
    :type sort_by: str
    :param direction: Direction : asc ou desc
    :type direction: str
    :param metric: Filtre par métrique (ex: accuracy, f1, auc, rmse, mae)
    :type metric: str
    :param dataset_name: Filtre par dataset
    :type dataset_name: str
    :param min_value: Valeur minimale
    :type min_value: float
    :param max_value: Valeur maximale
    :type max_value: float
    :param model_id: Filtre par ID modèle
    :type model_id: str
    :param author_id: Filtre par ID auteur
    :type author_id: str
    :param search: Recherche sur commentaire, dataset ou métrique
    :type search: str

    :rtype: PagedModelEntityModelEvaluation
    """
    return 'do some magic!'


def get_all_evaluation_v2_uri(page=None, size=None, sort_by=None, direction=None, metric=None, dataset_name=None, min_value=None, max_value=None, model_id=None, author_id=None, search=None):  # noqa: E501
    """Lister les évaluations (v2 via URI)

    Format enrichi v2 avec modelId, modelName, modelFramework et author compact. # noqa: E501

    :param page: 
    :type page: int
    :param size: 
    :type size: int
    :param sort_by: 
    :type sort_by: str
    :param direction: 
    :type direction: str
    :param metric: 
    :type metric: str
    :param dataset_name: 
    :type dataset_name: str
    :param min_value: 
    :type min_value: float
    :param max_value: 
    :type max_value: float
    :param model_id: 
    :type model_id: str
    :param author_id: 
    :type author_id: str
    :param search: 
    :type search: str

    :rtype: PagedModelEntityModelEvaluationV2DTO
    """
    return 'do some magic!'


def get_evaluation_by_id(id):  # noqa: E501
    """Récupérer une évaluation par ID (v1 / défaut)

     # noqa: E501

    :param id: 
    :type id: str

    :rtype: EntityModelEvaluation
    """
    return 'do some magic!'


def get_evaluation_by_id1(id, x_api_version):  # noqa: E501
    """Récupérer une évaluation par ID (v2 via en-tête X-API-Version: 2)

     # noqa: E501

    :param id: 
    :type id: str
    :param x_api_version: 
    :type x_api_version: str

    :rtype: InlineResponse2005
    """
    return 'do some magic!'


def get_evaluation_by_id_v2_uri(id):  # noqa: E501
    """Récupérer une évaluation par ID (v2 via URI)

     # noqa: E501

    :param id: 
    :type id: str

    :rtype: EntityModelEvaluationV2DTO
    """
    return 'do some magic!'


def get_evaluation_by_model(id, page=None, size=None, sort_by=None, direction=None):  # noqa: E501
    """Lister les évaluations d&#x27;un modèle

     # noqa: E501

    :param id: 
    :type id: str
    :param page: 
    :type page: int
    :param size: 
    :type size: int
    :param sort_by: 
    :type sort_by: str
    :param direction: 
    :type direction: str

    :rtype: PagedModelEntityModelEvaluation
    """
    return 'do some magic!'


def get_evaluation_by_model1(id, page=None, size=None, sort_by=None, direction=None):  # noqa: E501
    """Lister les évaluations d&#x27;un modèle

     # noqa: E501

    :param id: 
    :type id: str
    :param page: 
    :type page: int
    :param size: 
    :type size: int
    :param sort_by: 
    :type sort_by: str
    :param direction: 
    :type direction: str

    :rtype: PagedModelEntityModelEvaluation
    """
    return 'do some magic!'


def get_evaluation_by_model2(id, page=None, size=None, sort_by=None, direction=None):  # noqa: E501
    """Lister les évaluations d&#x27;un modèle

     # noqa: E501

    :param id: 
    :type id: str
    :param page: 
    :type page: int
    :param size: 
    :type size: int
    :param sort_by: 
    :type sort_by: str
    :param direction: 
    :type direction: str

    :rtype: PagedModelEntityModelEvaluation
    """
    return 'do some magic!'


def get_evaluation_by_user(id, page=None, size=None, sort_by=None, direction=None):  # noqa: E501
    """Lister les évaluations d&#x27;un utilisateur

     # noqa: E501

    :param id: 
    :type id: str
    :param page: 
    :type page: int
    :param size: 
    :type size: int
    :param sort_by: 
    :type sort_by: str
    :param direction: 
    :type direction: str

    :rtype: PagedModelEntityModelEvaluation
    """
    return 'do some magic!'


def get_evaluation_by_user1(id, page=None, size=None, sort_by=None, direction=None):  # noqa: E501
    """Lister les évaluations d&#x27;un utilisateur

     # noqa: E501

    :param id: 
    :type id: str
    :param page: 
    :type page: int
    :param size: 
    :type size: int
    :param sort_by: 
    :type sort_by: str
    :param direction: 
    :type direction: str

    :rtype: PagedModelEntityModelEvaluation
    """
    return 'do some magic!'


def get_evaluation_by_user2(id, page=None, size=None, sort_by=None, direction=None):  # noqa: E501
    """Lister les évaluations d&#x27;un utilisateur

     # noqa: E501

    :param id: 
    :type id: str
    :param page: 
    :type page: int
    :param size: 
    :type size: int
    :param sort_by: 
    :type sort_by: str
    :param direction: 
    :type direction: str

    :rtype: PagedModelEntityModelEvaluation
    """
    return 'do some magic!'
