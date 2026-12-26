# coding: utf-8

from __future__ import absolute_import

from flask import json
from six import BytesIO

from swagger_server.models.entity_model_map_string_object import EntityModelMapStringObject  # noqa: E501
from swagger_server.test import BaseTestCase


class TestRootController(BaseTestCase):
    """RootController integration test stubs"""

    def test_root_v1(self):
        """Test case for root_v1

        Point d'entrée de l'API (v1 / défaut)
        """
        response = self.client.open(
            '/api/v1',
            method='GET')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_root_v2_header(self):
        """Test case for root_v2_header

        Point d'entrée de l'API (v1 / défaut)
        """
        headers = [('x_api_version', 'x_api_version_example')]
        response = self.client.open(
            '/api',
            method='GET',
            headers=headers)
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))

    def test_root_v2_uri(self):
        """Test case for root_v2_uri

        Point d'entrée de l'API (v2 via URI)
        """
        response = self.client.open(
            '/api/v2',
            method='GET')
        self.assert200(response,
                       'Response body is : ' + response.data.decode('utf-8'))


if __name__ == '__main__':
    import unittest
    unittest.main()
