import connexion
import six

from swagger_server.models.entity_model_map_string_string import EntityModelMapStringString  # noqa: E501
from swagger_server.models.entity_model_model_full_dto import EntityModelModelFullDTO  # noqa: E501
from swagger_server.models.entity_model_model_v2_dto import EntityModelModelV2DTO  # noqa: E501
from swagger_server.models.inline_response2001 import InlineResponse2001  # noqa: E501
from swagger_server.models.inline_response2003 import InlineResponse2003  # noqa: E501
from swagger_server.models.model_create_dto import ModelCreateDTO  # noqa: E501
from swagger_server.models.paged_model_entity_model_model_preview_dto import PagedModelEntityModelModelPreviewDTO  # noqa: E501
from swagger_server.models.paged_model_entity_model_model_v2_dto import PagedModelEntityModelModelV2DTO  # noqa: E501
from swagger_server import util


def create_model(body):  # noqa: E501
    """Créer un modèle ML

     # noqa: E501

    :param body: 
    :type body: dict | bytes

    :rtype: EntityModelModelFullDTO
    """
    if connexion.request.is_json:
        body = ModelCreateDTO.from_dict(connexion.request.get_json())  # noqa: E501
    return 'do some magic!'


def create_model1(body):  # noqa: E501
    """Créer un modèle ML

     # noqa: E501

    :param body: 
    :type body: dict | bytes

    :rtype: EntityModelModelFullDTO
    """
    if connexion.request.is_json:
        body = ModelCreateDTO.from_dict(connexion.request.get_json())  # noqa: E501
    return 'do some magic!'


def create_model2(body):  # noqa: E501
    """Créer un modèle ML

     # noqa: E501

    :param body: 
    :type body: dict | bytes

    :rtype: EntityModelModelFullDTO
    """
    if connexion.request.is_json:
        body = ModelCreateDTO.from_dict(connexion.request.get_json())  # noqa: E501
    return 'do some magic!'


def delete_model(id):  # noqa: E501
    """Supprimer un modèle ML

     # noqa: E501

    :param id: 
    :type id: str

    :rtype: EntityModelMapStringString
    """
    return 'do some magic!'


def delete_model1(id):  # noqa: E501
    """Supprimer un modèle ML

     # noqa: E501

    :param id: 
    :type id: str

    :rtype: EntityModelMapStringString
    """
    return 'do some magic!'


def delete_model2(id):  # noqa: E501
    """Supprimer un modèle ML

     # noqa: E501

    :param id: 
    :type id: str

    :rtype: EntityModelMapStringString
    """
    return 'do some magic!'


def get_all_models(x_api_version, page=None, size=None, sort_by=None, direction=None, framework=None, tag=None, owner_id=None, min_downloads=None, metric=None, min_metric_value=None, search=None):  # noqa: E501
    """Lister les modèles ML (v2 via en-tête X-API-Version: 2)

    Supporte pagination, tri, filtrage (framework, tag, ownerId, minDownloads, metric, minMetricValue) et recherche (nom ou description). Versionnement via /api/v1/models ou en-tête X-API-Version: 1. # noqa: E501

    :param x_api_version: 
    :type x_api_version: str
    :param page: Numéro de page (0-based)
    :type page: int
    :param size: Taille de la page (1-100)
    :type size: int
    :param sort_by: Champ de tri : publishDate, name, framework, version, downloads
    :type sort_by: str
    :param direction: Direction : asc ou desc
    :type direction: str
    :param framework: Filtre par framework (ex: pytorch, sklearn, tensorflow, xgboost)
    :type framework: str
    :param tag: Filtre par tag
    :type tag: str
    :param owner_id: Filtre par identifiant du propriétaire
    :type owner_id: str
    :param min_downloads: Nombre minimal de téléchargements
    :type min_downloads: int
    :param metric: Filtre par métrique d&#x27;évaluation (ex: accuracy, f1, auc, rmse, mae)
    :type metric: str
    :param min_metric_value: Valeur minimale pour la métrique
    :type min_metric_value: float
    :param search: Recherche sur le nom ou la description
    :type search: str

    :rtype: InlineResponse2003
    """
    return 'do some magic!'


def get_all_models1(page=None, size=None, sort_by=None, direction=None, framework=None, tag=None, owner_id=None, min_downloads=None, metric=None, min_metric_value=None, search=None):  # noqa: E501
    """Lister les modèles ML (v1 / défaut)

    Supporte pagination, tri, filtrage (framework, tag, ownerId, minDownloads, metric, minMetricValue) et recherche (nom ou description). Versionnement via /api/v1/models ou en-tête X-API-Version: 1. # noqa: E501

    :param page: Numéro de page (0-based)
    :type page: int
    :param size: Taille de la page (1-100)
    :type size: int
    :param sort_by: Champ de tri : publishDate, name, framework, version, downloads
    :type sort_by: str
    :param direction: Direction : asc ou desc
    :type direction: str
    :param framework: Filtre par framework (ex: pytorch, sklearn, tensorflow, xgboost)
    :type framework: str
    :param tag: Filtre par tag
    :type tag: str
    :param owner_id: Filtre par identifiant du propriétaire
    :type owner_id: str
    :param min_downloads: Nombre minimal de téléchargements
    :type min_downloads: int
    :param metric: Filtre par métrique d&#x27;évaluation (ex: accuracy, f1, auc, rmse, mae)
    :type metric: str
    :param min_metric_value: Valeur minimale pour la métrique
    :type min_metric_value: float
    :param search: Recherche sur le nom ou la description
    :type search: str

    :rtype: PagedModelEntityModelModelPreviewDTO
    """
    return 'do some magic!'


def get_all_models_v2_uri(page=None, size=None, sort_by=None, direction=None, framework=None, tag=None, owner_id=None, min_downloads=None, metric=None, min_metric_value=None, search=None):  # noqa: E501
    """Lister les modèles ML (v2 via URI)

    Format enrichi v2 incluant apiVersion, description complète, evaluationCount et bestMetrics. # noqa: E501

    :param page: 
    :type page: int
    :param size: 
    :type size: int
    :param sort_by: 
    :type sort_by: str
    :param direction: 
    :type direction: str
    :param framework: 
    :type framework: str
    :param tag: 
    :type tag: str
    :param owner_id: 
    :type owner_id: str
    :param min_downloads: 
    :type min_downloads: int
    :param metric: 
    :type metric: str
    :param min_metric_value: 
    :type min_metric_value: float
    :param search: 
    :type search: str

    :rtype: PagedModelEntityModelModelV2DTO
    """
    return 'do some magic!'


def get_model_by_id(id):  # noqa: E501
    """Récupérer un modèle ML par ID (v1 / défaut)

     # noqa: E501

    :param id: 
    :type id: str

    :rtype: EntityModelModelFullDTO
    """
    return 'do some magic!'


def get_model_by_id1(id, x_api_version):  # noqa: E501
    """Récupérer un modèle ML par ID (v2 via en-tête X-API-Version: 2)

     # noqa: E501

    :param id: 
    :type id: str
    :param x_api_version: 
    :type x_api_version: str

    :rtype: InlineResponse2001
    """
    return 'do some magic!'


def get_model_by_id_v2_uri(id):  # noqa: E501
    """Récupérer un modèle ML par ID (v2 via URI)

     # noqa: E501

    :param id: 
    :type id: str

    :rtype: EntityModelModelV2DTO
    """
    return 'do some magic!'


def get_models_by_tags(tag, page=None, size=None, sort_by=None, direction=None):  # noqa: E501
    """Lister les modèles par tag

     # noqa: E501

    :param tag: 
    :type tag: str
    :param page: 
    :type page: int
    :param size: 
    :type size: int
    :param sort_by: 
    :type sort_by: str
    :param direction: 
    :type direction: str

    :rtype: PagedModelEntityModelModelPreviewDTO
    """
    return 'do some magic!'


def get_models_by_tags1(tag, page=None, size=None, sort_by=None, direction=None):  # noqa: E501
    """Lister les modèles par tag

     # noqa: E501

    :param tag: 
    :type tag: str
    :param page: 
    :type page: int
    :param size: 
    :type size: int
    :param sort_by: 
    :type sort_by: str
    :param direction: 
    :type direction: str

    :rtype: PagedModelEntityModelModelPreviewDTO
    """
    return 'do some magic!'


def get_models_by_tags2(tag, page=None, size=None, sort_by=None, direction=None):  # noqa: E501
    """Lister les modèles par tag

     # noqa: E501

    :param tag: 
    :type tag: str
    :param page: 
    :type page: int
    :param size: 
    :type size: int
    :param sort_by: 
    :type sort_by: str
    :param direction: 
    :type direction: str

    :rtype: PagedModelEntityModelModelPreviewDTO
    """
    return 'do some magic!'


def get_user_models(id, page=None, size=None, sort_by=None, direction=None):  # noqa: E501
    """Lister les modèles d&#x27;un utilisateur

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

    :rtype: PagedModelEntityModelModelPreviewDTO
    """
    return 'do some magic!'


def get_user_models1(id, page=None, size=None, sort_by=None, direction=None):  # noqa: E501
    """Lister les modèles d&#x27;un utilisateur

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

    :rtype: PagedModelEntityModelModelPreviewDTO
    """
    return 'do some magic!'


def get_user_models2(id, page=None, size=None, sort_by=None, direction=None):  # noqa: E501
    """Lister les modèles d&#x27;un utilisateur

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

    :rtype: PagedModelEntityModelModelPreviewDTO
    """
    return 'do some magic!'


def update_model(body, id):  # noqa: E501
    """Mettre à jour un modèle ML

     # noqa: E501

    :param body: 
    :type body: dict | bytes
    :param id: 
    :type id: str

    :rtype: EntityModelModelFullDTO
    """
    if connexion.request.is_json:
        body = ModelCreateDTO.from_dict(connexion.request.get_json())  # noqa: E501
    return 'do some magic!'


def update_model1(body, id):  # noqa: E501
    """Mettre à jour un modèle ML

     # noqa: E501

    :param body: 
    :type body: dict | bytes
    :param id: 
    :type id: str

    :rtype: EntityModelModelFullDTO
    """
    if connexion.request.is_json:
        body = ModelCreateDTO.from_dict(connexion.request.get_json())  # noqa: E501
    return 'do some magic!'


def update_model2(body, id):  # noqa: E501
    """Mettre à jour un modèle ML

     # noqa: E501

    :param body: 
    :type body: dict | bytes
    :param id: 
    :type id: str

    :rtype: EntityModelModelFullDTO
    """
    if connexion.request.is_json:
        body = ModelCreateDTO.from_dict(connexion.request.get_json())  # noqa: E501
    return 'do some magic!'
