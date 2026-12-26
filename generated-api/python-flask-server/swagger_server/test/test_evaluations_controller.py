# coding: utf-8

from __future__ import absolute_import

from flask import json
from six import BytesIO

from swagger_server.models.entity_model_evaluation import EntityModelEvaluation  # noqa: E501
from swagger_server.models.entity_model_evaluation_v2_dto import EntityModelEvaluationV2DTO  # noqa: E501
from swagger_server.models.entity_model_map_string_string import EntityModelMapStringString  # noqa: E501
from swagger_server.models.evaluation_create_dto import EvaluationCreateDTO  # noqa: E501
from swagger_server.models.inline_response2004 import InlineResponse2004  # noqa: E501
from swagger_server.models.inline_response2005 import InlineResponse2005  # noqa: E501
from swagger_server.models.paged_model_entity_model_evaluation import PagedModelEntityModelEvaluation  # noqa: E501
from swagger_server.models.paged_model_entity_model_evaluation_v2_dto import PagedModelEntityModelEvaluationV2DTO  # noqa: E501
from swagger_server.test import BaseTestCase


class TestEvaluationsController(BaseTestCase):
    """EvaluationsController integration test stubs"""

    def test_create_evaluation(self):
        """Test case for create_evaluation

        Créer une évaluation
        """
        body = EvaluationCreateDTO()
        response = self.client.open(
            '/api/evaluations',
            method='POST',
            data=json.dumps(body),
            content_type='application/json')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_create_evaluation1(self):
        """Test case for create_evaluation1

        Créer une évaluation
        """
        body = EvaluationCreateDTO()
        response = self.client.open(
            '/api/v2/evaluations',
            method='POST',
            data=json.dumps(body),
            content_type='application/json')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_create_evaluation2(self):
        """Test case for create_evaluation2

        Créer une évaluation
        """
        body = EvaluationCreateDTO()
        response = self.client.open(
            '/api/v1/evaluations',
            method='POST',
            data=json.dumps(body),
            content_type='application/json')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_delete_evaluation(self):
        """Test case for delete_evaluation

        Supprimer une évaluation
        """
        response = self.client.open(
            '/api/v2/evaluations/{id}'.format(id='id_example'),
            method='DELETE')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_delete_evaluation1(self):
        """Test case for delete_evaluation1

        Supprimer une évaluation
        """
        response = self.client.open(
            '/api/v1/evaluations/{id}'.format(id='id_example'),
            method='DELETE')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_delete_evaluation2(self):
        """Test case for delete_evaluation2

        Supprimer une évaluation
        """
        response = self.client.open(
            '/api/evaluations/{id}'.format(id='id_example'),
            method='DELETE')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_get_all_evaluation(self):
        """Test case for get_all_evaluation

        Lister les évaluations (v2 via en-tête X-API-Version: 2)
        """
        query_string = [('page', 0),
                        ('size', 10),
                        ('sort_by', 'publishDate'),
                        ('direction', 'desc'),
                        ('metric', 'metric_example'),
                        ('dataset_name', 'dataset_name_example'),
                        ('min_value', 3.4),
                        ('max_value', 3.4),
                        ('model_id', 'model_id_example'),
                        ('author_id', 'author_id_example'),
                        ('search', 'search_example')]
        headers = [('x_api_version', 'x_api_version_example')]
        response = self.client.open(
            '/api/evaluations',
            method='GET',
            headers=headers,
            query_string=query_string)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_get_all_evaluation1(self):
        """Test case for get_all_evaluation1

        Lister les évaluations (v1 / défaut)
        """
        query_string = [('page', 0),
                        ('size', 10),
                        ('sort_by', 'publishDate'),
                        ('direction', 'desc'),
                        ('metric', 'metric_example'),
                        ('dataset_name', 'dataset_name_example'),
                        ('min_value', 3.4),
                        ('max_value', 3.4),
                        ('model_id', 'model_id_example'),
                        ('author_id', 'author_id_example'),
                        ('search', 'search_example')]
        response = self.client.open(
            '/api/v1/evaluations',
            method='GET',
            query_string=query_string)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_get_all_evaluation_v2_uri(self):
        """Test case for get_all_evaluation_v2_uri

        Lister les évaluations (v2 via URI)
        """
        query_string = [('page', 0),
                        ('size', 10),
                        ('sort_by', 'publishDate'),
                        ('direction', 'desc'),
                        ('metric', 'metric_example'),
                        ('dataset_name', 'dataset_name_example'),
                        ('min_value', 3.4),
                        ('max_value', 3.4),
                        ('model_id', 'model_id_example'),
                        ('author_id', 'author_id_example'),
                        ('search', 'search_example')]
        response = self.client.open(
            '/api/v2/evaluations',
            method='GET',
            query_string=query_string)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_get_evaluation_by_id(self):
        """Test case for get_evaluation_by_id

        Récupérer une évaluation par ID (v1 / défaut)
        """
        response = self.client.open(
            '/api/v1/evaluations/{id}'.format(id='id_example'),
            method='GET')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_get_evaluation_by_id1(self):
        """Test case for get_evaluation_by_id1

        Récupérer une évaluation par ID (v2 via en-tête X-API-Version: 2)
        """
        headers = [('x_api_version', 'x_api_version_example')]
        response = self.client.open(
            '/api/evaluations/{id}'.format(id='id_example'),
            method='GET',
            headers=headers)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_get_evaluation_by_id_v2_uri(self):
        """Test case for get_evaluation_by_id_v2_uri

        Récupérer une évaluation par ID (v2 via URI)
        """
        response = self.client.open(
            '/api/v2/evaluations/{id}'.format(id='id_example'),
            method='GET')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_get_evaluation_by_model(self):
        """Test case for get_evaluation_by_model

        Lister les évaluations d'un modèle
        """
        query_string = [('page', 0),
                        ('size', 10),
                        ('sort_by', 'publishDate'),
                        ('direction', 'desc')]
        response = self.client.open(
            '/api/v1/evaluations/models/{id}'.format(id='id_example'),
            method='GET',
            query_string=query_string)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_get_evaluation_by_model1(self):
        """Test case for get_evaluation_by_model1

        Lister les évaluations d'un modèle
        """
        query_string = [('page', 0),
                        ('size', 10),
                        ('sort_by', 'publishDate'),
                        ('direction', 'desc')]
        response = self.client.open(
            '/api/v2/evaluations/models/{id}'.format(id='id_example'),
            method='GET',
            query_string=query_string)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_get_evaluation_by_model2(self):
        """Test case for get_evaluation_by_model2

        Lister les évaluations d'un modèle
        """
        query_string = [('page', 0),
                        ('size', 10),
                        ('sort_by', 'publishDate'),
                        ('direction', 'desc')]
        response = self.client.open(
            '/api/evaluations/models/{id}'.format(id='id_example'),
            method='GET',
            query_string=query_string)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_get_evaluation_by_user(self):
        """Test case for get_evaluation_by_user

        Lister les évaluations d'un utilisateur
        """
        query_string = [('page', 0),
                        ('size', 10),
                        ('sort_by', 'publishDate'),
                        ('direction', 'desc')]
        response = self.client.open(
            '/api/v2/evaluations/users/{id}'.format(id='id_example'),
            method='GET',
            query_string=query_string)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_get_evaluation_by_user1(self):
        """Test case for get_evaluation_by_user1

        Lister les évaluations d'un utilisateur
        """
        query_string = [('page', 0),
                        ('size', 10),
                        ('sort_by', 'publishDate'),
                        ('direction', 'desc')]
        response = self.client.open(
            '/api/evaluations/users/{id}'.format(id='id_example'),
            method='GET',
            query_string=query_string)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_get_evaluation_by_user2(self):
        """Test case for get_evaluation_by_user2

        Lister les évaluations d'un utilisateur
        """
        query_string = [('page', 0),
                        ('size', 10),
                        ('sort_by', 'publishDate'),
                        ('direction', 'desc')]
        response = self.client.open(
            '/api/v1/evaluations/users/{id}'.format(id='id_example'),
            method='GET',
            query_string=query_string)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))


if __name__ == '__main__':
    import unittest
    unittest.main()
