'use strict';

const Module = require('module');
const path = require('path');

const projectRoot = path.resolve(__dirname, '..');
const originalNodeModulePaths = Module._nodeModulePaths;

function isInsideProject(candidate) {
    const resolved = path.resolve(candidate);
    return resolved === path.join(projectRoot, 'node_modules')
        || resolved.startsWith(projectRoot + path.sep);
}

function isOutsideProjectAncestor(candidate) {
    const resolved = path.resolve(candidate);
    if (path.basename(resolved) !== 'node_modules') {
        return false;
    }
    const parentDir = path.dirname(resolved);
    const projectIsInsideParent = projectRoot === parentDir
        || projectRoot.startsWith(parentDir + path.sep);
    return projectIsInsideParent && !isInsideProject(resolved);
}

Module._nodeModulePaths = function (from) {
    return originalNodeModulePaths.call(this, from).filter((candidate) => {
        return !isOutsideProjectAncestor(candidate);
    });
};
