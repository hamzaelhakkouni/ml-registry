# coding: utf-8

from __future__ import absolute_import

from flask import json
from six import BytesIO

from swagger_server.models.entity_model_map_string_string import EntityModelMapStringString  # noqa: E501
from swagger_server.models.entity_model_model_full_dto import EntityModelModelFullDTO  # noqa: E501
from swagger_server.models.entity_model_model_v2_dto import EntityModelModelV2DTO  # noqa: E501
from swagger_server.models.inline_response2001 import InlineResponse2001  # noqa: E501
from swagger_server.models.inline_response2003 import InlineResponse2003  # noqa: E501
from swagger_server.models.model_create_dto import ModelCreateDTO  # noqa: E501
from swagger_server.models.paged_model_entity_model_model_preview_dto import PagedModelEntityModelModelPreviewDTO  # noqa: E501
from swagger_server.models.paged_model_entity_model_model_v2_dto import PagedModelEntityModelModelV2DTO  # noqa: E501
from swagger_server.test import BaseTestCase


class TestModelsController(BaseTestCase):
    """ModelsController integration test stubs"""

    def test_create_model(self):
        """Test case for create_model

        Créer un modèle ML
        """
        body = ModelCreateDTO()
        response = self.client.open(
            '/api/models',
            method='POST',
            data=json.dumps(body),
            content_type='application/json')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_create_model1(self):
        """Test case for create_model1

        Créer un modèle ML
        """
        body = ModelCreateDTO()
        response = self.client.open(
            '/api/v1/models',
            method='POST',
            data=json.dumps(body),
            content_type='application/json')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_create_model2(self):
        """Test case for create_model2

        Créer un modèle ML
        """
        body = ModelCreateDTO()
        response = self.client.open(
            '/api/v2/models',
            method='POST',
            data=json.dumps(body),
            content_type='application/json')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_delete_model(self):
        """Test case for delete_model

        Supprimer un modèle ML
        """
        response = self.client.open(
            '/api/v2/models/{id}'.format(id='id_example'),
            method='DELETE')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_delete_model1(self):
        """Test case for delete_model1

        Supprimer un modèle ML
        """
        response = self.client.open(
            '/api/v1/models/{id}'.format(id='id_example'),
            method='DELETE')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_delete_model2(self):
        """Test case for delete_model2

        Supprimer un modèle ML
        """
        response = self.client.open(
            '/api/models/{id}'.format(id='id_example'),
            method='DELETE')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_get_all_models(self):
        """Test case for get_all_models

        Lister les modèles ML (v2 via en-tête X-API-Version: 2)
        """
        query_string = [('page', 0),
                        ('size', 10),
                        ('sort_by', 'publishDate'),
                        ('direction', 'desc'),
                        ('framework', 'framework_example'),
                        ('tag', 'tag_example'),
                        ('owner_id', 'owner_id_example'),
                        ('min_downloads', 56),
                        ('metric', 'metric_example'),
                        ('min_metric_value', 3.4),
                        ('search', 'search_example')]
        headers = [('x_api_version', 'x_api_version_example')]
        response = self.client.open(
            '/api/models',
            method='GET',
            headers=headers,
            query_string=query_string)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_get_all_models1(self):
        """Test case for get_all_models1

        Lister les modèles ML (v1 / défaut)
        """
        query_string = [('page', 0),
                        ('size', 10),
                        ('sort_by', 'publishDate'),
                        ('direction', 'desc'),
                        ('framework', 'framework_example'),
                        ('tag', 'tag_example'),
                        ('owner_id', 'owner_id_example'),
                        ('min_downloads', 56),
                        ('metric', 'metric_example'),
                        ('min_metric_value', 3.4),
                        ('search', 'search_example')]
        response = self.client.open(
            '/api/v1/models',
            method='GET',
            query_string=query_string)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_get_all_models_v2_uri(self):
        """Test case for get_all_models_v2_uri

        Lister les modèles ML (v2 via URI)
        """
        query_string = [('page', 0),
                        ('size', 10),
                        ('sort_by', 'publishDate'),
                        ('direction', 'desc'),
                        ('framework', 'framework_example'),
                        ('tag', 'tag_example'),
                        ('owner_id', 'owner_id_example'),
                        ('min_downloads', 56),
                        ('metric', 'metric_example'),
                        ('min_metric_value', 3.4),
                        ('search', 'search_example')]
        response = self.client.open(
            '/api/v2/models',
            method='GET',
            query_string=query_string)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_get_model_by_id(self):
        """Test case for get_model_by_id

        Récupérer un modèle ML par ID (v1 / défaut)
        """
        response = self.client.open(
            '/api/v1/models/{id}'.format(id='id_example'),
            method='GET')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_get_model_by_id1(self):
        """Test case for get_model_by_id1

        Récupérer un modèle ML par ID (v2 via en-tête X-API-Version: 2)
        """
        headers = [('x_api_version', 'x_api_version_example')]
        response = self.client.open(
            '/api/models/{id}'.format(id='id_example'),
            method='GET',
            headers=headers)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_get_model_by_id_v2_uri(self):
        """Test case for get_model_by_id_v2_uri

        Récupérer un modèle ML par ID (v2 via URI)
        """
        response = self.client.open(
            '/api/v2/models/{id}'.format(id='id_example'),
            method='GET')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_get_models_by_tags(self):
        """Test case for get_models_by_tags

        Lister les modèles par tag
        """
        query_string = [('page', 0),
                        ('size', 10),
                        ('sort_by', 'publishDate'),
                        ('direction', 'desc')]
        response = self.client.open(
            '/api/v1/models/tags/{tag}'.format(tag='tag_example'),
            method='GET',
            query_string=query_string)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_get_models_by_tags1(self):
        """Test case for get_models_by_tags1

        Lister les modèles par tag
        """
        query_string = [('page', 0),
                        ('size', 10),
                        ('sort_by', 'publishDate'),
                        ('direction', 'desc')]
        response = self.client.open(
            '/api/models/tags/{tag}'.format(tag='tag_example'),
            method='GET',
            query_string=query_string)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_get_models_by_tags2(self):
        """Test case for get_models_by_tags2

        Lister les modèles par tag
        """
        query_string = [('page', 0),
                        ('size', 10),
                        ('sort_by', 'publishDate'),
                        ('direction', 'desc')]
        response = self.client.open(
            '/api/v2/models/tags/{tag}'.format(tag='tag_example'),
            method='GET',
            query_string=query_string)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_get_user_models(self):
        """Test case for get_user_models

        Lister les modèles d'un utilisateur
        """
        query_string = [('page', 0),
                        ('size', 10),
                        ('sort_by', 'publishDate'),
                        ('direction', 'desc')]
        response = self.client.open(
            '/api/v1/models/user/{id}'.format(id='id_example'),
            method='GET',
            query_string=query_string)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_get_user_models1(self):
        """Test case for get_user_models1

        Lister les modèles d'un utilisateur
        """
        query_string = [('page', 0),
                        ('size', 10),
                        ('sort_by', 'publishDate'),
                        ('direction', 'desc')]
        response = self.client.open(
            '/api/models/user/{id}'.format(id='id_example'),
            method='GET',
            query_string=query_string)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_get_user_models2(self):
        """Test case for get_user_models2

        Lister les modèles d'un utilisateur
        """
        query_string = [('page', 0),
                        ('size', 10),
                        ('sort_by', 'publishDate'),
                        ('direction', 'desc')]
        response = self.client.open(
            '/api/v2/models/user/{id}'.format(id='id_example'),
            method='GET',
            query_string=query_string)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_update_model(self):
        """Test case for update_model

        Mettre à jour un modèle ML
        """
        body = ModelCreateDTO()
        response = self.client.open(
            '/api/v2/models/{id}'.format(id='id_example'),
            method='PUT',
            data=json.dumps(body),
            content_type='application/json')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_update_model1(self):
        """Test case for update_model1

        Mettre à jour un modèle ML
        """
        body = ModelCreateDTO()
        response = self.client.open(
            '/api/v1/models/{id}'.format(id='id_example'),
            method='PUT',
            data=json.dumps(body),
            content_type='application/json')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_update_model2(self):
        """Test case for update_model2

        Mettre à jour un modèle ML
        """
        body = ModelCreateDTO()
        response = self.client.open(
            '/api/models/{id}'.format(id='id_example'),
            method='PUT',
            data=json.dumps(body),
            content_type='application/json')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))


if __name__ == '__main__':
    import unittest
    unittest.main()
