# coding: utf-8

from __future__ import absolute_import

from flask import json
from six import BytesIO

from swagger_server.models.entity_model_map_string_string import EntityModelMapStringString  # noqa: E501
from swagger_server.models.entity_model_user import EntityModelUser  # noqa: E501
from swagger_server.models.entity_model_user_v2_dto import EntityModelUserV2DTO  # noqa: E501
from swagger_server.models.inline_response200 import InlineResponse200  # noqa: E501
from swagger_server.models.inline_response2002 import InlineResponse2002  # noqa: E501
from swagger_server.models.paged_model_entity_model_user import PagedModelEntityModelUser  # noqa: E501
from swagger_server.models.paged_model_entity_model_user_v2_dto import PagedModelEntityModelUserV2DTO  # noqa: E501
from swagger_server.models.user import User  # noqa: E501
from swagger_server.test import BaseTestCase


class TestUsersController(BaseTestCase):
    """UsersController integration test stubs"""

    def test_create_user(self):
        """Test case for create_user

        Créer un utilisateur
        """
        body = User()
        response = self.client.open(
            '/api/v2/users',
            method='POST',
            data=json.dumps(body),
            content_type='application/json')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_create_user1(self):
        """Test case for create_user1

        Créer un utilisateur
        """
        body = User()
        response = self.client.open(
            '/api/users',
            method='POST',
            data=json.dumps(body),
            content_type='application/json')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_create_user2(self):
        """Test case for create_user2

        Créer un utilisateur
        """
        body = User()
        response = self.client.open(
            '/api/v1/users',
            method='POST',
            data=json.dumps(body),
            content_type='application/json')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_delete_user(self):
        """Test case for delete_user

        Supprimer un utilisateur
        """
        response = self.client.open(
            '/api/users/{id}'.format(id='id_example'),
            method='DELETE')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_delete_user1(self):
        """Test case for delete_user1

        Supprimer un utilisateur
        """
        response = self.client.open(
            '/api/v1/users/{id}'.format(id='id_example'),
            method='DELETE')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_delete_user2(self):
        """Test case for delete_user2

        Supprimer un utilisateur
        """
        response = self.client.open(
            '/api/v2/users/{id}'.format(id='id_example'),
            method='DELETE')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_get_all_users(self):
        """Test case for get_all_users

        Lister les utilisateurs (v2 via en-tête X-API-Version: 2)
        """
        query_string = [('page', 0),
                        ('size', 10),
                        ('sort_by', 'registerDate'),
                        ('direction', 'desc'),
                        ('organization', 'organization_example'),
                        ('city', 'city_example'),
                        ('country', 'country_example'),
                        ('search', 'search_example')]
        headers = [('x_api_version', 'x_api_version_example')]
        response = self.client.open(
            '/api/users',
            method='GET',
            headers=headers,
            query_string=query_string)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_get_all_users1(self):
        """Test case for get_all_users1

        Lister les utilisateurs (v1 / défaut)
        """
        query_string = [('page', 0),
                        ('size', 10),
                        ('sort_by', 'registerDate'),
                        ('direction', 'desc'),
                        ('organization', 'organization_example'),
                        ('city', 'city_example'),
                        ('country', 'country_example'),
                        ('search', 'search_example')]
        response = self.client.open(
            '/api/v1/users',
            method='GET',
            query_string=query_string)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_get_all_users_v2_uri(self):
        """Test case for get_all_users_v2_uri

        Lister les utilisateurs (v2 via URI)
        """
        query_string = [('page', 0),
                        ('size', 10),
                        ('sort_by', 'registerDate'),
                        ('direction', 'desc'),
                        ('organization', 'organization_example'),
                        ('city', 'city_example'),
                        ('country', 'country_example'),
                        ('search', 'search_example')]
        response = self.client.open(
            '/api/v2/users',
            method='GET',
            query_string=query_string)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_get_user_by_id_v2_uri(self):
        """Test case for get_user_by_id_v2_uri

        Récupérer un utilisateur par ID (v2 via URI)
        """
        response = self.client.open(
            '/api/v2/users/{id}'.format(id='id_example'),
            method='GET')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_get_users_by_id(self):
        """Test case for get_users_by_id

        Récupérer un utilisateur par ID (v2 via en-tête X-API-Version: 2)
        """
        headers = [('x_api_version', 'x_api_version_example')]
        response = self.client.open(
            '/api/users/{id}'.format(id='id_example'),
            method='GET',
            headers=headers)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_get_users_by_id1(self):
        """Test case for get_users_by_id1

        Récupérer un utilisateur par ID (v1 / défaut)
        """
        response = self.client.open(
            '/api/v1/users/{id}'.format(id='id_example'),
            method='GET')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_update_user(self):
        """Test case for update_user

        Mettre à jour un utilisateur
        """
        body = User()
        response = self.client.open(
            '/api/users/{id}'.format(id='id_example'),
            method='PUT',
            data=json.dumps(body),
            content_type='application/json')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_update_user1(self):
        """Test case for update_user1

        Mettre à jour un utilisateur
        """
        body = User()
        response = self.client.open(
            '/api/v1/users/{id}'.format(id='id_example'),
            method='PUT',
            data=json.dumps(body),
            content_type='application/json')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_update_user2(self):
        """Test case for update_user2

        Mettre à jour un utilisateur
        """
        body = User()
        response = self.client.open(
            '/api/v2/users/{id}'.format(id='id_example'),
            method='PUT',
            data=json.dumps(body),
            content_type='application/json')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))


if __name__ == '__main__':
    import unittest
    unittest.main()
