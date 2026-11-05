import tempfile
import unittest
from pathlib import Path
from runtime_identity import compare, eligible, inventory


class RuntimeIdentityTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.repo, self.live = Path(self.temp.name) / 'repo', Path(self.temp.name) / 'live'
        self.repo.mkdir()
        self.live.mkdir()

    def put(self, root, name, contents='source'):
        path = root / name
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(contents)
        return path

    def test_matches_ignore_runtime_data_and_private_configs(self):
        for root in [self.repo, self.live]:
            self.put(root, 'erp/module.py')
            self.put(root, 'web/main.js')
        self.put(self.live, 'erp/__pycache__/module.pyc', 'cache')
        self.put(self.live, 'erp/private-config.json', 'private')
        self.put(self.live, 'web/test_ui.js', 'test')
        result, _ = compare(self.repo, self.live)
        self.assertTrue(result['matches'])
        self.assertEqual(result['repositoryTreeSHA256'], result['liveTreeSHA256'])
        self.assertEqual(result['repositoryFiles'], 2)

    def test_detects_difference_missing_extra_and_deleted_tracked_source(self):
        self.put(self.repo, 'server.py', 'new')
        self.put(self.live, 'server.py', 'old')
        self.put(self.repo, 'web/main.js')
        self.put(self.live, 'backend_methods/extra.py')
        result, _ = compare(self.repo, self.live, ['erp/deleted.py'])
        self.assertFalse(result['matches'])
        self.assertEqual([item['path'] for item in result['different']], ['server.py'])
        self.assertEqual(result['missingFromLive'], ['web/main.js'])
        self.assertEqual(result['extraInLive'], ['backend_methods/extra.py'])
        self.assertIn('erp/deleted.py', result['repositoryReadErrors'])

    def test_source_symlinks_are_not_followed(self):
        target = self.put(self.repo, 'other.txt', 'private')
        (self.repo / 'server.py').symlink_to(target)
        hashes, errors = inventory(self.repo)
        self.assertEqual(hashes, {})
        self.assertIn('server.py', errors)
        (self.live / 'erp').symlink_to(self.repo, target_is_directory=True)
        _, errors = inventory(self.live)
        self.assertIn('erp/', errors)

    def test_empty_source_does_not_claim_parity(self):
        result, _ = compare(self.repo, self.live)
        self.assertFalse(result['matches'])
        self.assertTrue(eligible('erp/app_surfaces.json'))
        self.assertFalse(eligible('erp/.env'))
        self.assertFalse(eligible('work/mysql-config.json'))


if __name__ == '__main__':
    unittest.main()
