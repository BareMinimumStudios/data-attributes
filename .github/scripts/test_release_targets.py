import unittest

from release_targets import resolve


class ReleaseTargetsTest(unittest.TestCase):
    def test_supported_combinations(self):
        for mc, java, second in (("1.20.1", 17, "forge"), ("1.21.1", 21, "neoforge"), ("26.3", 25, "neoforge")):
            with self.subTest(mc=mc):
                self.assertEqual(resolve(mc), (java, ("fabric", second)))
                for loader in ("fabric", second):
                    self.assertEqual(resolve(mc, loader), (java, (loader,)))

    def test_invalid_combinations_fail_before_publish(self):
        for mc, loader in (("1.20.1", "neoforge"), ("1.21.1", "forge"), ("26.3", "forge"), ("unknown", "all")):
            with self.subTest(mc=mc, loader=loader), self.assertRaises(SystemExit):
                resolve(mc, loader)
